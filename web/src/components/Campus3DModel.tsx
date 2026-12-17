import { useEffect, useMemo, useRef, useState } from 'react';
import * as THREE from 'three';
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js';
import { motion } from 'motion/react';
import {
  Compass,
  MapPin,
  Maximize2,
  Minimize2,
  Pause,
  Play,
  RotateCcw,
} from 'lucide-react';
import type { CampusPin } from '../types/campus';

interface Campus3DModelProps {
  pins: CampusPin[];
  hasLiveGps: boolean;
  onLocatePinById: (pinId: string) => void;
}

interface Landmark3DConfig {
  id: string;
  label: string;
  zone: string;
  pos: [number, number, number];
  accentColor: string;
}

const LANDMARKS_3D: Landmark3DConfig[] = [
  {
    id: 'gate_main',
    label: 'Main Gates',
    zone: 'Campus Entry',
    pos: [-4.4, 0, 3.6],
    accentColor: '#34D399',
  },
  {
    id: 'vc_secretariat_office',
    label: 'Old Admin Complex',
    zone: 'West Wing',
    pos: [-4.1, 0, -2.5],
    accentColor: '#F87171',
  },
  {
    id: 'audi_old',
    label: 'Auditorium Old',
    zone: 'West Wing',
    pos: [-2.1, 0, -3.7],
    accentColor: '#FB923C',
  },
  {
    id: 'electronics_lab',
    label: 'Electronics & CS Labs',
    zone: 'Spiderfy Hub',
    pos: [-1.9, 0, -0.4],
    accentColor: '#FB7185',
  },
  {
    id: 'campus_transport',
    label: 'Points Stop',
    zone: 'Central Spine',
    pos: [-1.1, 0, 2.3],
    accentColor: '#E0B483',
  },
  {
    id: 'central_library',
    label: 'Central Library',
    zone: 'East Wing',
    pos: [1.6, 0, -0.8],
    accentColor: '#60A5FA',
  },
  {
    id: 'new_1_smart_class',
    label: 'Smart Class Block',
    zone: 'East Complex',
    pos: [4.0, 0, -2.8],
    accentColor: '#FBBF24',
  },
  {
    id: 'new_building_mosque',
    label: 'Campus Mosque',
    zone: 'East Sanctuary',
    pos: [4.2, 0, 1.3],
    accentColor: '#34D399',
  },
  {
    id: 'campus_cafeteria',
    label: 'University Cafeteria',
    zone: 'Central Spine',
    pos: [1.6, 0, 2.8],
    accentColor: '#F59E0B',
  },
];

type CameraPreset = 'ISO' | 'AERIAL' | 'GATE';

const PRESET_VIEWS: Record<
  CameraPreset,
  { pos: [number, number, number]; target: [number, number, number] }
> = {
  ISO: { pos: [9.8, 7.6, 10.6], target: [0.2, 0.5, 0.1] },
  AERIAL: { pos: [0.4, 14.2, 5.2], target: [0, 0, 0] },
  GATE: { pos: [-7.8, 3.8, 8.2], target: [-0.8, 0.6, 0.2] },
};

export function Campus3DModel({
  pins,
  hasLiveGps,
  onLocatePinById,
}: Campus3DModelProps) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const [selectedId, setSelectedId] = useState<string>('new_1_smart_class');
  const [hoveredId, setHoveredId] = useState<string | null>(null);
  const [autoRotate, setAutoRotate] = useState<boolean>(true);
  const [isExpanded, setIsExpanded] = useState<boolean>(false);
  const [webglUnavailable, setWebglUnavailable] = useState<boolean>(false);

  const selectedIdRef = useRef(selectedId);
  selectedIdRef.current = selectedId;
  const autoRotateRef = useRef(autoRotate);
  autoRotateRef.current = autoRotate;

  const cameraGlideRef = useRef<{
    active: boolean;
    pos: THREE.Vector3;
    target: THREE.Vector3;
  }>({
    active: false,
    pos: new THREE.Vector3(...PRESET_VIEWS.ISO.pos),
    target: new THREE.Vector3(...PRESET_VIEWS.ISO.target),
  });

  const activeLandmark = useMemo(
    () =>
      LANDMARKS_3D.find((item) => item.id === (hoveredId ?? selectedId)) ??
      LANDMARKS_3D[6],
    [hoveredId, selectedId]
  );

  const activePin = useMemo(
    () => pins.find((p) => p.id === activeLandmark.id),
    [pins, activeLandmark.id]
  );

  const triggerPreset = (preset: CameraPreset) => {
    const view = PRESET_VIEWS[preset];
    cameraGlideRef.current = {
      active: true,
      pos: new THREE.Vector3(...view.pos),
      target: new THREE.Vector3(...view.target),
    };
  };

  const focusLandmark = (id: string) => {
    setSelectedId(id);
    const lm = LANDMARKS_3D.find((item) => item.id === id);
    if (!lm) return;
    const [lx, , lz] = lm.pos;
    cameraGlideRef.current = {
      active: true,
      pos: new THREE.Vector3(lx + 5.8, 5.4, lz + 6.4),
      target: new THREE.Vector3(lx * 0.65, 0.5, lz * 0.65),
    };
  };

  useEffect(() => {
    const container = containerRef.current;
    if (!container) return;

    let renderer: THREE.WebGLRenderer;
    try {
      renderer = new THREE.WebGLRenderer({
        antialias: true,
        alpha: true,
        powerPreference: 'high-performance',
      });
    } catch {
      setWebglUnavailable(true);
      return;
    }

    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.setSize(container.clientWidth || 420, container.clientHeight || 300);
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.12;
    container.innerHTML = '';
    container.appendChild(renderer.domElement);

    const scene = new THREE.Scene();

    const camera = new THREE.PerspectiveCamera(
      40,
      (container.clientWidth || 420) / Math.max(container.clientHeight || 300, 1),
      0.1,
      100
    );
    camera.position.set(...PRESET_VIEWS.ISO.pos);

    const controls = new OrbitControls(camera, renderer.domElement);
    controls.enableDamping = true;
    controls.dampingFactor = 0.055;
    controls.rotateSpeed = 0.72;
    controls.zoomSpeed = 0.85;
    controls.enablePan = false;
    controls.minDistance = 5.8;
    controls.maxDistance = 19.5;
    controls.minPolarAngle = 0.28;
    controls.maxPolarAngle = Math.PI / 2.22;
    controls.target.set(...PRESET_VIEWS.ISO.target);

    // Stop camera preset glide immediately if user grabs the 3D scene
    const onControlStart = () => {
      cameraGlideRef.current.active = false;
    };
    controls.addEventListener('start', onControlStart);

    // Lighting: Warm Golden-Hour Sunlight + Cool Sky Hemisphere + Brass Rim
    const hemiLight = new THREE.HemisphereLight('#FDE8CE', '#2A1E15', 0.92);
    scene.add(hemiLight);

    const sunLight = new THREE.DirectionalLight('#FFE4C4', 2.15);
    sunLight.position.set(8.5, 13.5, 7.5);
    sunLight.castShadow = true;
    sunLight.shadow.mapSize.set(1024, 1024);
    sunLight.shadow.camera.near = 1;
    sunLight.shadow.camera.far = 36;
    sunLight.shadow.camera.left = -9;
    sunLight.shadow.camera.right = 9;
    sunLight.shadow.camera.top = 9;
    sunLight.shadow.camera.bottom = -9;
    sunLight.shadow.bias = -0.0005;
    scene.add(sunLight);

    const rimLight = new THREE.DirectionalLight('#60A5FA', 0.55);
    rimLight.position.set(-9, 5, -8);
    scene.add(rimLight);

    // Disposable resource tracking
    const disposables: Array<{ dispose: () => void }> = [];
    const track = <T extends { dispose: () => void }>(res: T): T => {
      disposables.push(res);
      return res;
    };

    // Shared Architectural Materials
    const espressoMat = track(
      new THREE.MeshStandardMaterial({
        color: '#231811',
        roughness: 0.72,
        metalness: 0.14,
      })
    );
    const groundMat = track(
      new THREE.MeshStandardMaterial({
        color: '#2F2218',
        roughness: 0.85,
        metalness: 0.08,
      })
    );
    const brassMat = track(
      new THREE.MeshStandardMaterial({
        color: '#E0B483',
        roughness: 0.28,
        metalness: 0.78,
      })
    );
    const lawnMat = track(
      new THREE.MeshStandardMaterial({
        color: '#1D4D3B',
        roughness: 0.88,
        metalness: 0.05,
      })
    );
    const creamWallMat = track(
      new THREE.MeshStandardMaterial({
        color: '#F4EDE3',
        roughness: 0.45,
        metalness: 0.06,
      })
    );
    const terracottaMat = track(
      new THREE.MeshStandardMaterial({
        color: '#C25949',
        roughness: 0.52,
        metalness: 0.1,
      })
    );
    const glassMat = track(
      new THREE.MeshPhysicalMaterial({
        color: '#60A5FA',
        roughness: 0.14,
        metalness: 0.22,
        transmission: 0.35,
        transparent: true,
        opacity: 0.86,
      })
    );
    const domeWhiteMat = track(
      new THREE.MeshStandardMaterial({
        color: '#FAF8F5',
        roughness: 0.25,
        metalness: 0.12,
      })
    );
    const roadMat = track(
      new THREE.MeshStandardMaterial({
        color: '#3C2F24',
        roughness: 0.78,
        metalness: 0.08,
      })
    );

    // 1. Chamfered Espresso Campus Diorama Plinth
    const plinth = new THREE.Mesh(
      track(new THREE.BoxGeometry(12.2, 0.48, 9.6)),
      espressoMat
    );
    plinth.position.y = -0.26;
    plinth.receiveShadow = true;
    scene.add(plinth);

    const brassTrim = new THREE.Mesh(
      track(new THREE.BoxGeometry(12.36, 0.12, 9.76)),
      brassMat
    );
    brassTrim.position.y = -0.45;
    scene.add(brassTrim);

    const surface = new THREE.Mesh(
      track(new THREE.BoxGeometry(11.6, 0.08, 9.0)),
      groundMat
    );
    surface.position.y = -0.02;
    surface.receiveShadow = true;
    scene.add(surface);

    // Subtle Brass Grid Helper on Campus Ground
    const gridHelper = new THREE.GridHelper(11.2, 16, '#E0B483', '#4A3626');
    gridHelper.position.y = 0.025;
    (gridHelper.material as THREE.Material).transparent = true;
    (gridHelper.material as THREE.Material).opacity = 0.22;
    scene.add(gridHelper);

    // Green Courtyard Lawns (East & West Quads)
    const eastLawn = new THREE.Mesh(
      track(new THREE.BoxGeometry(4.4, 0.05, 5.2)),
      lawnMat
    );
    eastLawn.position.set(2.9, 0.02, -0.3);
    eastLawn.receiveShadow = true;
    scene.add(eastLawn);

    const westLawn = new THREE.Mesh(
      track(new THREE.BoxGeometry(4.2, 0.05, 4.4)),
      lawnMat
    );
    westLawn.position.set(-3.1, 0.02, -1.6);
    westLawn.receiveShadow = true;
    scene.add(westLawn);

    // Central Campus Dividing Spine Road (diagonal artery from SW gate to NE wing)
    const spineRoad = new THREE.Mesh(
      track(new THREE.BoxGeometry(0.78, 0.06, 10.6)),
      roadMat
    );
    spineRoad.position.set(-0.2, 0.025, 0.2);
    spineRoad.rotation.y = Math.PI / 6.2;
    spineRoad.receiveShadow = true;
    scene.add(spineRoad);

    const spineCenterLine = new THREE.Mesh(
      track(new THREE.BoxGeometry(0.06, 0.07, 10.2)),
      brassMat
    );
    spineCenterLine.position.set(-0.2, 0.03, 0.2);
    spineCenterLine.rotation.y = Math.PI / 6.2;
    scene.add(spineCenterLine);

    // Stylized Low-Poly Warm Campus Trees along Dividing Spine
    const foliageMat = track(
      new THREE.MeshStandardMaterial({ color: '#2E7D5B', roughness: 0.78 })
    );
    const trunkMat = track(
      new THREE.MeshStandardMaterial({ color: '#6E472B', roughness: 0.85 })
    );
    const treeCoords: Array<[number, number]> = [
      [-3.1, 2.7],
      [-2.1, 1.4],
      [-0.4, -0.9],
      [0.8, -2.5],
      [2.8, 1.7],
      [5.1, -0.6],
      [-5.1, -0.5],
    ];
    treeCoords.forEach(([tx, tz]) => {
      const trunk = new THREE.Mesh(
        track(new THREE.CylinderGeometry(0.06, 0.08, 0.34, 7)),
        trunkMat
      );
      trunk.position.set(tx, 0.17, tz);
      trunk.castShadow = true;
      scene.add(trunk);

      const canopy = new THREE.Mesh(
        track(new THREE.DodecahedronGeometry(0.24, 0)),
        foliageMat
      );
      canopy.position.set(tx, 0.45, tz);
      canopy.castShadow = true;
      scene.add(canopy);
    });

    // Interactive Landmark Groups + Hit Targets
    const buildingMeshes: THREE.Object3D[] = [];
    const beaconMap = new Map<string, THREE.Mesh>();
    const spiderRings: THREE.Mesh[] = [];

    const registerLandmark = (
      id: string,
      group: THREE.Group,
      accentHex: string,
      beaconHeight: number
    ) => {
      group.traverse((child) => {
        if ((child as THREE.Mesh).isMesh) {
          child.userData.landmarkId = id;
          child.castShadow = true;
          child.receiveShadow = true;
        }
      });
      buildingMeshes.push(group);
      scene.add(group);

      // Levitating Diamond Beacon over each building
      const beacon = new THREE.Mesh(
        track(new THREE.OctahedronGeometry(0.18, 0)),
        track(
          new THREE.MeshStandardMaterial({
            color: accentHex,
            emissive: accentHex,
            emissiveIntensity: 0.45,
            roughness: 0.2,
            metalness: 0.65,
          })
        )
      );
      beacon.position.set(group.position.x, beaconHeight, group.position.z);
      beacon.userData.baseY = beaconHeight;
      beacon.userData.landmarkId = id;
      scene.add(beacon);
      beaconMap.set(id, beacon);
    };

    // --- Landmark 1: Main Gates (Twin Brass-Capped Arches) ---
    {
      const g = new THREE.Group();
      g.position.set(-4.4, 0, 3.6);
      [-0.55, 0.55].forEach((offset) => {
        const pillar = new THREE.Mesh(
          track(new THREE.BoxGeometry(0.28, 0.92, 0.28)),
          creamWallMat
        );
        pillar.position.set(offset, 0.46, 0);
        g.add(pillar);
        const cap = new THREE.Mesh(
          track(new THREE.BoxGeometry(0.36, 0.14, 0.36)),
          brassMat
        );
        cap.position.set(offset, 0.98, 0);
        g.add(cap);
      });
      const lintel = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.5, 0.2, 0.3)),
        brassMat
      );
      lintel.position.set(0, 1.06, 0);
      g.add(lintel);
      registerLandmark('gate_main', g, '#34D399', 1.65);
    }

    // --- Landmark 2: Old Academic & Admin Complex (West Terracotta Wing) ---
    {
      const g = new THREE.Group();
      g.position.set(-4.1, 0, -2.5);
      const base = new THREE.Mesh(
        track(new THREE.BoxGeometry(2.1, 0.72, 1.4)),
        creamWallMat
      );
      base.position.y = 0.36;
      g.add(base);
      const upper = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.6, 0.44, 1.0)),
        terracottaMat
      );
      upper.position.y = 0.94;
      g.add(upper);
      const crown = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.72, 0.08, 1.12)),
        brassMat
      );
      crown.position.y = 1.2;
      g.add(crown);
      registerLandmark('vc_secretariat_office', g, '#F87171', 1.75);
    }

    // --- Landmark 3: Auditorium Old (Stepped Cylindrical Drum) ---
    {
      const g = new THREE.Group();
      g.position.set(-2.1, 0, -3.7);
      const drum = new THREE.Mesh(
        track(new THREE.CylinderGeometry(0.75, 0.85, 0.65, 16)),
        terracottaMat
      );
      drum.position.y = 0.325;
      g.add(drum);
      const roof = new THREE.Mesh(
        track(new THREE.CylinderGeometry(0.55, 0.8, 0.28, 16)),
        brassMat
      );
      roof.position.y = 0.79;
      g.add(roof);
      registerLandmark('audi_old', g, '#FB923C', 1.45);
    }

    // --- Landmark 4: Electronics & Computer Labs (Spiderfy Rotating Dual-Rings) ---
    {
      const g = new THREE.Group();
      g.position.set(-1.9, 0, -0.4);
      const labBox = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.45, 0.62, 1.15)),
        creamWallMat
      );
      labBox.position.y = 0.31;
      g.add(labBox);
      const glassBand = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.5, 0.24, 1.2)),
        glassMat
      );
      glassBand.position.y = 0.45;
      g.add(glassBand);

      const ring1 = new THREE.Mesh(
        track(new THREE.TorusGeometry(0.68, 0.04, 10, 32)),
        brassMat
      );
      ring1.position.y = 1.05;
      ring1.rotation.x = Math.PI / 2.6;
      g.add(ring1);
      spiderRings.push(ring1);

      const ring2 = new THREE.Mesh(
        track(new THREE.TorusGeometry(0.52, 0.035, 10, 32)),
        glassMat
      );
      ring2.position.y = 1.05;
      ring2.rotation.y = Math.PI / 4;
      g.add(ring2);
      spiderRings.push(ring2);

      registerLandmark('electronics_lab', g, '#FB7185', 1.75);
    }

    // --- Landmark 5: Points Stop Transit Canopy ---
    {
      const g = new THREE.Group();
      g.position.set(-1.1, 0, 2.3);
      const deck = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.5, 0.1, 0.7)),
        espressoMat
      );
      deck.position.y = 0.05;
      g.add(deck);
      const canopy = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.45, 0.1, 0.75)),
        brassMat
      );
      canopy.position.y = 0.62;
      canopy.rotation.z = -0.08;
      g.add(canopy);
      [-0.55, 0.55].forEach((px) => {
        const post = new THREE.Mesh(
          track(new THREE.CylinderGeometry(0.05, 0.05, 0.55, 8)),
          creamWallMat
        );
        post.position.set(px, 0.32, 0);
        g.add(post);
      });
      registerLandmark('campus_transport', g, '#E0B483', 1.25);
    }

    // --- Landmark 6: Central Digital Library (Rotunda) ---
    {
      const g = new THREE.Group();
      g.position.set(1.6, 0, -0.8);
      const rotunda = new THREE.Mesh(
        track(new THREE.CylinderGeometry(0.95, 1.05, 0.78, 24)),
        creamWallMat
      );
      rotunda.position.y = 0.39;
      g.add(rotunda);
      const glassRotunda = new THREE.Mesh(
        track(new THREE.CylinderGeometry(0.88, 0.88, 0.45, 24)),
        glassMat
      );
      glassRotunda.position.y = 0.92;
      g.add(glassRotunda);
      const ringCrown = new THREE.Mesh(
        track(new THREE.TorusGeometry(0.9, 0.07, 12, 32)),
        brassMat
      );
      ringCrown.rotation.x = Math.PI / 2;
      ringCrown.position.y = 1.15;
      g.add(ringCrown);
      registerLandmark('central_library', g, '#60A5FA', 1.75);
    }

    // --- Landmark 7: New Academic & Smart Classrooms Complex ---
    {
      const g = new THREE.Group();
      g.position.set(4.0, 0, -2.8);
      const mainWing = new THREE.Mesh(
        track(new THREE.BoxGeometry(2.3, 1.05, 1.3)),
        creamWallMat
      );
      mainWing.position.y = 0.525;
      g.add(mainWing);
      const facadeGlass = new THREE.Mesh(
        track(new THREE.BoxGeometry(2.36, 0.56, 1.0)),
        glassMat
      );
      facadeGlass.position.y = 0.65;
      g.add(facadeGlass);
      const roof = new THREE.Mesh(
        track(new THREE.BoxGeometry(2.45, 0.12, 1.45)),
        brassMat
      );
      roof.position.y = 1.11;
      g.add(roof);
      registerLandmark('new_1_smart_class', g, '#FBBF24', 1.75);
    }

    // --- Landmark 8: Campus Mosque (White Sanctuary + Dome + Minarets) ---
    {
      const g = new THREE.Group();
      g.position.set(4.2, 0, 1.3);
      const hall = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.5, 0.68, 1.5)),
        domeWhiteMat
      );
      hall.position.y = 0.34;
      g.add(hall);
      const dome = new THREE.Mesh(
        track(
          new THREE.SphereGeometry(0.54, 20, 14, 0, Math.PI * 2, 0, Math.PI / 2)
        ),
        domeWhiteMat
      );
      dome.position.y = 0.68;
      g.add(dome);
      const finial = new THREE.Mesh(
        track(new THREE.ConeGeometry(0.06, 0.24, 10)),
        brassMat
      );
      finial.position.y = 1.3;
      g.add(finial);
      [
        [-0.68, -0.68],
        [0.68, -0.68],
      ].forEach(([mx, mz]) => {
        const minaret = new THREE.Mesh(
          track(new THREE.CylinderGeometry(0.08, 0.11, 1.35, 10)),
          domeWhiteMat
        );
        minaret.position.set(mx, 0.675, mz);
        g.add(minaret);
        const cap = new THREE.Mesh(
          track(new THREE.ConeGeometry(0.11, 0.22, 10)),
          brassMat
        );
        cap.position.set(mx, 1.44, mz);
        g.add(cap);
      });
      registerLandmark('new_building_mosque', g, '#34D399', 1.85);
    }

    // --- Landmark 9: University Cafeteria Pavilion ---
    {
      const g = new THREE.Group();
      g.position.set(1.6, 0, 2.8);
      const cafeBody = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.55, 0.56, 1.05)),
        creamWallMat
      );
      cafeBody.position.y = 0.28;
      g.add(cafeBody);
      const awning = new THREE.Mesh(
        track(new THREE.BoxGeometry(1.75, 0.1, 1.25)),
        brassMat
      );
      awning.position.y = 0.62;
      g.add(awning);
      registerLandmark('campus_cafeteria', g, '#F59E0B', 1.35);
    }

    // Dynamic Route Ribbon & Traveling Energy Orb from Gate -> Active Landmark
    let routeCurve = new THREE.CatmullRomCurve3([
      new THREE.Vector3(-4.4, 0.18, 3.6),
      new THREE.Vector3(-0.2, 0.45, 0.4),
      new THREE.Vector3(4.0, 0.28, -2.8),
    ]);
    let routeMesh: THREE.Mesh | null = null;
    const routeMat = track(
      new THREE.MeshStandardMaterial({
        color: '#34D399',
        emissive: '#34D399',
        emissiveIntensity: 0.7,
        roughness: 0.25,
      })
    );
    const rebuildRouteRibbon = (targetId: string) => {
      if (routeMesh) {
        scene.remove(routeMesh);
        routeMesh.geometry.dispose();
        routeMesh = null;
      }
      const target = LANDMARKS_3D.find((item) => item.id === targetId);
      if (!target || target.id === 'gate_main') return;
      const start = new THREE.Vector3(-4.4, 0.18, 3.6);
      const end = new THREE.Vector3(target.pos[0], 0.22, target.pos[2]);
      const mid = start.clone().lerp(end, 0.5);
      mid.y += 1.05;
      routeCurve = new THREE.CatmullRomCurve3([start, mid, end]);
      const geo = new THREE.TubeGeometry(routeCurve, 36, 0.045, 8, false);
      routeMesh = new THREE.Mesh(geo, routeMat);
      scene.add(routeMesh);
    };
    rebuildRouteRibbon(selectedIdRef.current);

    const orbMesh = new THREE.Mesh(
      track(new THREE.SphereGeometry(0.11, 14, 14)),
      track(
        new THREE.MeshStandardMaterial({
          color: '#FAF6F0',
          emissive: '#E0B483',
          emissiveIntensity: 1.2,
        })
      )
    );
    scene.add(orbMesh);

    // WebGL Raycaster for Hover + Click-to-Focus
    const raycaster = new THREE.Raycaster();
    const pointer = new THREE.Vector2();
    let pointerDownPos = { x: 0, y: 0 };

    const pickLandmark = (clientX: number, clientY: number): string | null => {
      const rect = renderer.domElement.getBoundingClientRect();
      pointer.x = ((clientX - rect.left) / rect.width) * 2 - 1;
      pointer.y = -((clientY - rect.top) / rect.height) * 2 + 1;
      raycaster.setFromCamera(pointer, camera);
      const hits = raycaster.intersectObjects(buildingMeshes, true);
      if (hits.length === 0) return null;
      return (hits[0].object.userData.landmarkId as string) ?? null;
    };

    const onPointerMove = (e: PointerEvent) => {
      const hitId = pickLandmark(e.clientX, e.clientY);
      setHoveredId(hitId);
      renderer.domElement.style.cursor = hitId ? 'pointer' : 'grab';
    };

    const onPointerDown = (e: PointerEvent) => {
      pointerDownPos = { x: e.clientX, y: e.clientY };
    };

    const onPointerUp = (e: PointerEvent) => {
      const dist = Math.hypot(
        e.clientX - pointerDownPos.x,
        e.clientY - pointerDownPos.y
      );
      if (dist > 6) return; // Dragging, not clicking
      const hitId = pickLandmark(e.clientX, e.clientY);
      if (hitId) {
        focusLandmark(hitId);
      }
    };

    renderer.domElement.addEventListener('pointermove', onPointerMove);
    renderer.domElement.addEventListener('pointerdown', onPointerDown);
    renderer.domElement.addEventListener('pointerup', onPointerUp);

    // ResizeObserver keeps 3D canvas razor-sharp on resize & expand toggle
    const resizeObserver = new ResizeObserver((entries) => {
      for (const entry of entries) {
        const { width, height } = entry.contentRect;
        if (width > 0 && height > 0) {
          camera.aspect = width / height;
          camera.updateProjectionMatrix();
          renderer.setSize(width, height);
        }
      }
    });
    resizeObserver.observe(container);

    // Animation Frame Loop
    let lastSelectedForRoute = selectedIdRef.current;
    const clock = new THREE.Clock();
    let rafId = 0;

    const animate = () => {
      rafId = requestAnimationFrame(animate);
      const t = clock.getElapsedTime();

      if (lastSelectedForRoute !== selectedIdRef.current) {
        lastSelectedForRoute = selectedIdRef.current;
        rebuildRouteRibbon(lastSelectedForRoute);
      }

      // Smooth Camera Preset / Landmark Focus Interpolation
      if (cameraGlideRef.current.active) {
        camera.position.lerp(cameraGlideRef.current.pos, 0.08);
        controls.target.lerp(cameraGlideRef.current.target, 0.09);
        if (
          camera.position.distanceTo(cameraGlideRef.current.pos) < 0.05 &&
          controls.target.distanceTo(cameraGlideRef.current.target) < 0.04
        ) {
          cameraGlideRef.current.active = false;
        }
      }

      // Subtle Auto-Orbit Turntable
      controls.autoRotate = autoRotateRef.current && !cameraGlideRef.current.active;
      controls.autoRotateSpeed = 0.72;
      controls.update();

      // Rotate Spiderfy Rings smoothly
      if (spiderRings[0]) spiderRings[0].rotation.z = t * 0.9;
      if (spiderRings[1]) spiderRings[1].rotation.x = -t * 1.15;

      // Bob Beacons & Highlight Selected/Hovered
      beaconMap.forEach((beacon, id) => {
        const baseY = (beacon.userData.baseY as number) || 1.6;
        const isCurrent = id === selectedIdRef.current;
        beacon.position.y = baseY + Math.sin(t * 2.6 + baseY) * 0.12;
        beacon.rotation.y = t * (isCurrent ? 2.4 : 1.1);
        const s = isCurrent ? 1.45 + Math.sin(t * 4) * 0.12 : 0.85;
        beacon.scale.setScalar(s);
      });

      // Animate Energy Orb along 3D Route Curve
      if (selectedIdRef.current !== 'gate_main') {
        orbMesh.visible = true;
        const progress = (t * 0.34) % 1;
        orbMesh.position.copy(routeCurve.getPointAt(progress));
      } else {
        orbMesh.visible = false;
      }

      renderer.render(scene, camera);
    };

    animate();

    return () => {
      cancelAnimationFrame(rafId);
      resizeObserver.disconnect();
      controls.removeEventListener('start', onControlStart);
      controls.dispose();
      renderer.domElement.removeEventListener('pointermove', onPointerMove);
      renderer.domElement.removeEventListener('pointerdown', onPointerDown);
      renderer.domElement.removeEventListener('pointerup', onPointerUp);
      if (routeMesh) routeMesh.geometry.dispose();
      disposables.forEach((d) => d.dispose());
      renderer.dispose();
    };
  }, []);

  const heightClass = isExpanded ? 'h-[420px] sm:h-[460px]' : 'h-64 sm:h-72';

  return (
    <div
      className={`espresso-glass-card relative overflow-hidden rounded-[28px] p-4 sm:p-5 transition-all duration-300 ${
        isExpanded ? 'lg:col-span-2' : ''
      }`}
    >
      {/* Top 3D Viewport Controls Bar */}
      <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <span className="relative flex h-2.5 w-2.5">
            <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-[#34D399] opacity-75" />
            <span className="relative inline-flex h-2.5 w-2.5 rounded-full bg-[#34D399]" />
          </span>
          <span className="font-mono text-[10.5px] font-bold uppercase tracking-wider text-[#F4D9B6]">
            3D Campus Diorama • Drag to Orbit
          </span>
        </div>

        <div className="flex items-center gap-1.5">
          {(['ISO', 'AERIAL', 'GATE'] as CameraPreset[]).map((preset) => (
            <button
              key={preset}
              type="button"
              onClick={() => triggerPreset(preset)}
              className="rounded-full border border-[#E0B483]/25 bg-[#1A130E]/75 px-2.5 py-1 font-mono text-[10px] font-semibold text-[#F4D9B6] transition hover:border-[#E0B483] hover:text-[#FAF6F0] cursor-pointer"
            >
              {preset}
            </button>
          ))}
          <button
            type="button"
            onClick={() => setAutoRotate((prev) => !prev)}
            aria-label={autoRotate ? 'Pause auto-orbit' : 'Resume auto-orbit'}
            className="rounded-full border border-[#E0B483]/25 bg-[#1A130E]/75 p-1.5 text-[#E0B483] transition hover:border-[#E0B483] cursor-pointer"
          >
            {autoRotate ? <Pause className="h-3 w-3" /> : <Play className="h-3 w-3" />}
          </button>
          <button
            type="button"
            onClick={() => setIsExpanded((prev) => !prev)}
            aria-label={isExpanded ? 'Compact 3D view' : 'Expand 3D view'}
            className="rounded-full border border-[#E0B483]/25 bg-[#1A130E]/75 p-1.5 text-[#E0B483] transition hover:border-[#E0B483] cursor-pointer"
          >
            {isExpanded ? (
              <Minimize2 className="h-3 w-3" />
            ) : (
              <Maximize2 className="h-3 w-3" />
            )}
          </button>
        </div>
      </div>

      {/* Real-Time WebGL 3D Canvas Stage */}
      <div
        className={`relative w-full overflow-hidden rounded-2xl border border-[#E0B483]/20 bg-gradient-to-b from-[#17100B] to-[#100A06] ${heightClass}`}
      >
        {webglUnavailable ? (
          <div className="flex h-full flex-col items-center justify-center gap-2 p-6 text-center">
            <Compass className="h-8 w-8 text-[#E0B483]" />
            <p className="font-display text-sm font-bold text-[#FAF6F0]">
              Interactive 3D Campus Preview
            </p>
            <p className="max-w-xs text-xs text-[#C4B09D]">
              WebGL hardware acceleration is unavailable in this browser session. Use
              the building selector below to jump directly to any pin on the map.
            </p>
          </div>
        ) : (
          <div ref={containerRef} className="h-full w-full touch-none" />
        )}

        {/* Top-Left Live Status Pill */}
        <div className="pointer-events-none absolute left-3 top-3 flex items-center gap-1.5 rounded-full border border-[#E0B483]/25 bg-[#1A130E]/80 px-2.5 py-1 backdrop-blur-md">
          <span className="font-mono text-[9.5px] font-bold text-[#E0B483]">
            {hasLiveGps ? 'GPS LOCKED' : '360° LIVE 3D'}
          </span>
        </div>

        {/* Reset Orbit Hint */}
        <button
          type="button"
          onClick={() => triggerPreset('ISO')}
          aria-label="Reset 3D camera"
          className="absolute right-3 top-3 inline-flex items-center gap-1 rounded-full border border-[#E0B483]/25 bg-[#1A130E]/80 px-2.5 py-1 font-mono text-[9.5px] font-semibold text-[#F4D9B6] backdrop-blur-md hover:border-[#E0B483] cursor-pointer"
        >
          <RotateCcw className="h-2.5 w-2.5" />
          Reset
        </button>
      </div>

      {/* Clickable 3D Building Quick-Focus Chips */}
      <div className="mt-3 flex items-center gap-1.5 overflow-x-auto pb-1">
        {LANDMARKS_3D.map((lm) => {
          const isCurrent = lm.id === selectedId;
          return (
            <button
              key={lm.id}
              type="button"
              onClick={() => focusLandmark(lm.id)}
              className={`inline-flex shrink-0 items-center gap-1.5 rounded-full border px-2.5 py-1 font-display text-[10.5px] font-semibold transition cursor-pointer ${
                isCurrent
                  ? 'border-[#E0B483] bg-[#E0B483] text-[#1A130E]'
                  : 'border-[#E0B483]/25 bg-[#1A130E]/65 text-[#F4D9B6] hover:border-[#E0B483]/60'
              }`}
            >
              <span
                className="h-2 w-2 rounded-full"
                style={{
                  backgroundColor: isCurrent ? '#1A130E' : lm.accentColor,
                }}
              />
              <span>{lm.label}</span>
            </button>
          );
        })}
      </div>

      {/* Active Building Action Strip */}
      <div className="mt-2.5 flex items-center justify-between gap-3 rounded-2xl border border-[#E0B483]/25 bg-[#1A130E]/75 px-3.5 py-2.5">
        <div className="min-w-0">
          <p className="font-mono text-[10px] uppercase tracking-wider text-[#E0B483]">
            {activeLandmark.zone}
          </p>
          <p className="truncate font-display text-xs sm:text-sm font-bold text-[#FAF6F0]">
            {activePin?.name ?? activeLandmark.label}
          </p>
        </div>
        <motion.button
          type="button"
          whileHover={{ scale: 1.04 }}
          whileTap={{ scale: 0.95 }}
          onClick={() => onLocatePinById(activeLandmark.id)}
          className="inline-flex shrink-0 items-center gap-1 rounded-full bg-[#E0B483] px-3.5 py-1.5 font-display text-[11px] font-bold text-[#1A130E] hover:bg-[#ECC79C] cursor-pointer"
        >
          <MapPin className="h-3 w-3" />
          <span>Locate</span>
        </motion.button>
      </div>
    </div>
  );
}
