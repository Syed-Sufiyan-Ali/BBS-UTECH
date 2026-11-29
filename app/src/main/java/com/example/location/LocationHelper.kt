package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.data.model.UserLocation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class LocationHelper(private val context: Context) : LocationListener, SensorEventListener {

    private val locationManager: LocationManager? by lazy {
        try {
            context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        } catch (_: Exception) {
            null
        }
    }

    private val fusedLocationClient: FusedLocationProviderClient? by lazy {
        try {
            LocationServices.getFusedLocationProviderClient(context)
        } catch (_: Exception) {
            null
        }
    }

    private val sensorManager: SensorManager? by lazy {
        try {
            context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        } catch (_: Exception) {
            null
        }
    }

    // Real GPS location only — null until a real device fix is received
    private val _currentLocation = MutableStateFlow<UserLocation?>(null)
    val currentLocation: StateFlow<UserLocation?> = _currentLocation.asStateFlow()

    private val _compassAzimuth = MutableStateFlow(0f)
    val compassAzimuth: StateFlow<Float> = _compassAzimuth.asStateFlow()

    private val _isGpsActive = MutableStateFlow(false)
    val isGpsActive: StateFlow<Boolean> = _isGpsActive.asStateFlow()

    private var lastEmittedAzimuth = 0f
    private var lastSensorUpdateTime = 0L
    private var currentFixTokenSource: CancellationTokenSource? = null
    private var legacyCancellationSignal: CancellationSignal? = null

    private fun isPermissionGranted(): Boolean {
        return try {
            val fine = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            fine || coarse
        } catch (_: Exception) {
            false
        }
    }

    private val _hasLocationPermission = MutableStateFlow(isPermissionGranted())
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var isListeningToLocation = false
    private var isListeningToFused = false
    private var isListeningToSensor = false

    private val fusedCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { applyRealLocation(it) }
        }
    }

    private fun applyRealLocation(location: Location) {
        _currentLocation.value = UserLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            isSimulated = false,
            label = "Live GPS Location",
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null
        )
        _isGpsActive.value = true
    }

    fun checkHasPermission(): Boolean {
        val has = isPermissionGranted()
        _hasLocationPermission.value = has
        return has
    }

    @SuppressLint("MissingPermission")
    fun requestFreshLocationFix() {
        if (!checkHasPermission()) {
            _isGpsActive.value = false
            return
        }

        // 1. Try FusedLocationProviderClient active getCurrentLocation + lastLocation
        try {
            currentFixTokenSource?.cancel()
            val cts = CancellationTokenSource()
            currentFixTokenSource = cts
            fusedLocationClient?.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                ?.addOnSuccessListener { loc ->
                    if (loc != null) applyRealLocation(loc)
                }
            fusedLocationClient?.lastLocation
                ?.addOnSuccessListener { loc ->
                    if (loc != null && _currentLocation.value == null) {
                        applyRealLocation(loc)
                    }
                }
        } catch (_: Exception) { }

        // 2. Also ask Android LocationManagerCompat for an immediate single fix across enabled providers
        try {
            val lm = locationManager ?: return
            legacyCancellationSignal?.cancel()
            val signal = CancellationSignal()
            legacyCancellationSignal = signal
            val provider = when {
                try { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) } catch (_: Exception) { false } ->
                    LocationManager.GPS_PROVIDER
                try { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { false } ->
                    LocationManager.NETWORK_PROVIDER
                else -> null
            }
            if (provider != null) {
                LocationManagerCompat.getCurrentLocation(
                    lm,
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { loc ->
                    if (loc != null) applyRealLocation(loc)
                }
            }
        } catch (_: Exception) { }
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (!checkHasPermission() || locationManager == null) {
            _isGpsActive.value = false
            return
        }

        try {
            // Pull freshest last-known real fix immediately
            val lastGps = try { locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (_: Exception) { null }
            val lastNetwork = try { locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { null }
            val lastPassive = try { locationManager?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) } catch (_: Exception) { null }

            val best = listOfNotNull(lastGps, lastNetwork, lastPassive)
                .maxByOrNull { it.time }

            if (best != null && _currentLocation.value == null) {
                applyRealLocation(best)
            }

            requestFreshLocationFix()

            if (!isListeningToFused) {
                try {
                    val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
                        .setMinUpdateIntervalMillis(1000L)
                        .setMinUpdateDistanceMeters(1f)
                        .build()
                    fusedLocationClient?.requestLocationUpdates(
                        req,
                        fusedCallback,
                        Looper.getMainLooper()
                    )
                    isListeningToFused = true
                    _isGpsActive.value = true
                } catch (_: Exception) { }
            }

            if (!isListeningToLocation) {
                val isGpsEnabled = try { locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true } catch (_: Exception) { false }
                val isNetEnabled = try { locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true } catch (_: Exception) { false }

                val providersToListen = mutableListOf<String>()
                if (isGpsEnabled) providersToListen.add(LocationManager.GPS_PROVIDER)
                if (isNetEnabled) providersToListen.add(LocationManager.NETWORK_PROVIDER)
                if (providersToListen.isEmpty()) providersToListen.add(LocationManager.PASSIVE_PROVIDER)

                for (prov in providersToListen) {
                    try {
                        locationManager?.requestLocationUpdates(
                            prov,
                            2000L, // 2 seconds interval for smooth live GPS tracking
                            1f,    // 1 meter displacement
                            this,
                            Looper.getMainLooper()
                        )
                        isListeningToLocation = true
                        _isGpsActive.value = true
                    } catch (_: Exception) { }
                }
            }
        } catch (_: Exception) {
            _isGpsActive.value = false
        }

        if (!isListeningToSensor) {
            try {
                sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)?.let { sensor ->
                    sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                    isListeningToSensor = true
                }
            } catch (_: Exception) { }
        }
    }

    fun stopLocationUpdates() {
        try {
            currentFixTokenSource?.cancel()
            legacyCancellationSignal?.cancel()
            if (isListeningToFused) {
                fusedLocationClient?.removeLocationUpdates(fusedCallback)
                isListeningToFused = false
            }
            if (isListeningToLocation) {
                locationManager?.removeUpdates(this)
                isListeningToLocation = false
            }
            if (isListeningToSensor) {
                sensorManager?.unregisterListener(this)
                isListeningToSensor = false
            }
            _isGpsActive.value = false
        } catch (_: Exception) { }
    }

    fun setSimulatedLocation(userLocation: UserLocation) {
        _currentLocation.value = userLocation
    }

    fun switchToLiveGps() {
        if (checkHasPermission()) {
            startLocationUpdates()
            requestFreshLocationFix()
        }
    }

    override fun onLocationChanged(location: Location) {
        try {
            applyRealLocation(location)
        } catch (_: Exception) { }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        try {
            val now = System.currentTimeMillis()
            if (now - lastSensorUpdateTime < 150) return

            if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR && event.values.isNotEmpty()) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                val azimuthDegrees = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                val normalized = (azimuthDegrees + 360) % 360

                if (abs(normalized - lastEmittedAzimuth) >= 4f) {
                    lastEmittedAzimuth = normalized
                    lastSensorUpdateTime = now
                    _compassAzimuth.value = normalized
                }
            }
        } catch (_: Exception) { }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onProviderEnabled(provider: String) {
        startLocationUpdates()
    }
    override fun onProviderDisabled(provider: String) {}
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
}
