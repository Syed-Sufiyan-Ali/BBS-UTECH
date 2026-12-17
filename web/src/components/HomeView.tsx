import { useMemo, useState, type MouseEvent } from 'react';
import {
  AnimatePresence,
  motion,
  useMotionTemplate,
  useMotionValue,
  useSpring,
} from 'motion/react';
import {
  ArrowRight,
  Bus,
  CalendarDays,
  Code2,
  Compass,
  Map as MapIcon,
  MapPin,
  Navigation,
  Route,
  Search,
  Sparkles,
  Users,
  X,
} from 'lucide-react';
import {
  BUILDINGS,
  CAMPUS_PINS,
  FLOORS,
  SCHEDULE_DEPARTMENTS,
} from '../data/campusData';
import type {
  AppTab,
  CampusPin,
  ClassScheduleItem,
  UserLocation,
} from '../types/campus';
import { searchPins } from '../utils/geo';
import { Campus3DModel } from './Campus3DModel';

interface HomeViewProps {
  userLocation: UserLocation | null;
  nextClass: ClassScheduleItem | null;
  onNavigateTab: (tab: AppTab) => void;
  onSelectPin: (pin: CampusPin) => void;
  onLocatePinOnMap: (pin: CampusPin) => void;
  onLocatePinById: (pinId: string) => void;
  onOpenBusTimings: () => void;
}

const EASE_OUT: [number, number, number, number] = [0.22, 1, 0.36, 1];
const SPRING_TACTILE = { type: 'spring' as const, stiffness: 360, damping: 24, mass: 0.8 };

const QUICK_PIN_ITEMS: Array<{ id: string; label: string; tag: string }> = [
  { id: 'gate_main', label: 'Main Gates', tag: 'Entry' },
  { id: 'central_library', label: 'Central Library', tag: 'Study' },
  { id: 'new_1_smart_class', label: 'Smart Class', tag: 'Lecture' },
  { id: 'campus_transport', label: 'Points Stop', tag: 'Transit' },
  { id: 'campus_cafeteria', label: 'Cafeteria', tag: 'Dining' },
  { id: 'electronics_lab', label: 'Electronics Lab', tag: 'Lab' },
  { id: 'new_building_mosque', label: 'Campus Mosque', tag: 'Masjid' },
  { id: 'campus_atm', label: 'HBL / Campus ATM', tag: 'Utility' },
];

const DEV_TEAM = [
  'Syed Sufiyan Ali',
  'Atif Ubed Soomro',
  'Bilal Abbasi',
  'Arham Qureshi',
];

export function HomeView({
  userLocation,
  nextClass,
  onNavigateTab,
  onSelectPin,
  onLocatePinOnMap,
  onLocatePinById,
  onOpenBusTimings,
}: HomeViewProps) {
  const [searchQuery, setSearchQuery] = useState('');

  // Cursor spotlight coordinates across Hero stage
  const mouseX = useMotionValue(680);
  const mouseY = useMotionValue(220);
  const smoothX = useSpring(mouseX, { stiffness: 120, damping: 24 });
  const smoothY = useSpring(mouseY, { stiffness: 120, damping: 24 });
  const spotlightBg = useMotionTemplate`radial-gradient(460px circle at ${smoothX}px ${smoothY}px, rgba(224, 180, 131, 0.16), transparent 68%)`;

  const handleHeroMouseMove = (e: MouseEvent<HTMLElement>) => {
    const rect = e.currentTarget.getBoundingClientRect();
    mouseX.set(e.clientX - rect.left);
    mouseY.set(e.clientY - rect.top);
  };

  const searchResults = useMemo(() => {
    if (!searchQuery.trim()) return [];
    return searchPins(CAMPUS_PINS, searchQuery).slice(0, 6);
  }, [searchQuery]);

  const campusZones = [
    {
      index: '01',
      badge: 'West of Dividing Road',
      title: 'Old Academic & Admin Complex',
      summary:
        'Vice Chancellor Secretariat, Registrar, Examinations Branch, Finance, Admissions Directorate, and Engineering Technology labs & workshops.',
      accentDot: 'bg-[#B3261E]',
      badgeTone: 'bg-[#FCE8E6] text-[#B3261E] border-[#F2B8B5]',
      cta: 'Locate Main Gate',
      onClick: () => onLocatePinById('gate_main'),
    },
    {
      index: '02',
      badge: 'Central Campus Spine',
      title: 'Campus Dividing Road',
      summary:
        'Main pedestrian and vehicle artery connecting Main Gates, Campus Masjid, University Cafeteria, Hostels, and the Points Stop terminal.',
      accentDot: 'bg-[#0B57D0]',
      badgeTone: 'bg-[#E8F0FE] text-[#0B57D0] border-[#D3E3FD]',
      cta: 'Trace Campus Spine',
      onClick: () => onNavigateTab('OUTDOOR_MAP'),
    },
    {
      index: '03',
      badge: 'East of Dividing Road',
      title: 'New Academic & Skill Complex',
      summary:
        'Computer Science & AI labs, Skill Development Directorate, Central Digital Library, Medical Unit, Smart Classrooms, Auditorium, and Sports Grounds.',
      accentDot: 'bg-[#0F9D58]',
      badgeTone: 'bg-[#E6F4EA] text-[#137333] border-[#CBE6D3]',
      cta: 'Locate Smart Class',
      onClick: () => onLocatePinById('new_1_smart_class'),
    },
  ];

  return (
    <div className="space-y-10 pb-24 lg:pb-16">
      {/* =================================================================== */}
      {/* 1. ARCHITECTURAL ESPRESSO & BRASS GOLD HERO STAGE                   */}
      {/* =================================================================== */}
      <section
        onMouseMove={handleHeroMouseMove}
        className="hero-espresso-stage relative overflow-hidden rounded-[32px] border border-[#4A3626] p-6 sm:p-10 lg:p-12 text-[#FAF6F0]"
      >
        {/* Subtle Architectural Topo Grid + Cursor-Tracking Warm Spotlight */}
        <div
          aria-hidden="true"
          className="topo-grid-dark pointer-events-none absolute inset-0 opacity-65"
        />
        <motion.div
          aria-hidden="true"
          style={{ background: spotlightBg }}
          className="pointer-events-none absolute inset-0 transition-opacity duration-300"
        />

        {/* Ambient Floating Auras */}
        <motion.div
          aria-hidden="true"
          animate={{ scale: [1, 1.09, 1], opacity: [0.35, 0.58, 0.35] }}
          transition={{ duration: 9, repeat: Infinity, ease: 'easeInOut' }}
          className="pointer-events-none absolute -top-28 -right-24 h-80 w-80 rounded-full bg-[#E0B483]/20 blur-3xl"
        />
        <motion.div
          aria-hidden="true"
          animate={{ scale: [1, 1.12, 1], opacity: [0.22, 0.42, 0.22] }}
          transition={{ duration: 11, repeat: Infinity, ease: 'easeInOut', delay: 1.4 }}
          className="pointer-events-none absolute -bottom-28 -left-24 h-72 w-72 rounded-full bg-[#34D399]/15 blur-3xl"
        />

        <div className="relative grid gap-9 lg:grid-cols-[1.15fr_0.85fr] lg:items-center">
          {/* LEFT COLUMN: IDENTITY, HEADLINE, SPRING CTAs, QUICK SEARCH */}
          <div className="space-y-6">
            <motion.div
              initial={{ opacity: 0, y: 12 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.45, ease: EASE_OUT }}
              className="flex flex-wrap items-center gap-3"
            >
              <motion.div
                whileHover={{ rotate: 6, scale: 1.05 }}
                transition={SPRING_TACTILE}
                className="h-13 w-13 shrink-0 overflow-hidden rounded-full border-2 border-[#E0B483] bg-[#1A130E] shadow-[0_8px_22px_-4px_rgba(224,180,131,0.4)]"
              >
                <img
                  src="/bbsutsd-logo.png"
                  alt="BBSUTSD Signature Emblem"
                  className="h-full w-full object-cover"
                />
              </motion.div>
              <div className="inline-flex items-center gap-2 rounded-full border border-[#E0B483]/35 bg-[#FAF6F0]/10 px-3.5 py-1.5 text-xs font-semibold text-[#F4D9B6] backdrop-blur-md">
                <Sparkles className="h-3.5 w-3.5 text-[#E0B483]" />
                <span>BBS-UTECH Khairpur Mirs • Smart Campus Atlas</span>
              </div>
            </motion.div>

            <motion.h1
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.55, delay: 0.08, ease: EASE_OUT }}
              className="font-display text-3xl sm:text-5xl font-extrabold tracking-tight text-[#FAF6F0] leading-[1.09]"
            >
              Every lab, hall, and bus stop—
              <span className="bg-gradient-to-r from-[#E0B483] via-[#F4D9B6] to-[#E0B483] bg-clip-text text-transparent">
                mapped cleanly
              </span>
              .
            </motion.h1>

            <motion.p
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.55, delay: 0.16, ease: EASE_OUT }}
              className="max-w-xl text-sm sm:text-base leading-relaxed text-[#D7C7B7]"
            >
              Your living campus atlas for{' '}
              <strong className="font-semibold text-[#FAF6F0]">
                BBSUTSD Khairpur Mirs
              </strong>
              —trace live walking paths from your exact GPS spot or campus gates, browse
              department lecture schedules, and check all 7 morning bus &amp; coaster timings.
            </motion.p>

            {/* Primary Spring-Pressed CTAs */}
            <motion.div
              initial={{ opacity: 0, y: 16 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.55, delay: 0.24, ease: EASE_OUT }}
              className="flex flex-wrap items-center gap-3"
            >
              <motion.button
                type="button"
                whileHover={{ y: -2, scale: 1.02 }}
                whileTap={{ scale: 0.96 }}
                transition={SPRING_TACTILE}
                onClick={() => onNavigateTab('OUTDOOR_MAP')}
                className="inline-flex items-center gap-2 rounded-full bg-[#E0B483] px-6 py-3.5 font-display text-sm font-bold text-[#1A130E] shadow-[0_12px_28px_-6px_rgba(224,180,131,0.48)] hover:bg-[#ECC79C] cursor-pointer"
              >
                <Navigation className="h-4 w-4" />
                <span>Launch Campus Map</span>
              </motion.button>

              <motion.button
                type="button"
                whileHover={{ y: -2, scale: 1.02 }}
                whileTap={{ scale: 0.96 }}
                transition={SPRING_TACTILE}
                onClick={onOpenBusTimings}
                className="inline-flex items-center gap-2 rounded-full border border-[#E0B483]/35 bg-[#FAF6F0]/10 px-5 py-3.5 font-display text-sm font-semibold text-[#FAF6F0] backdrop-blur-md hover:border-[#E0B483]/65 hover:bg-[#FAF6F0]/16 cursor-pointer"
              >
                <Bus className="h-4 w-4 text-[#E0B483]" />
                <span>Bus &amp; Coaster (7)</span>
              </motion.button>
            </motion.div>

            {/* Frosted Quick Landmark Search Pill */}
            <motion.div
              initial={{ opacity: 0, y: 14 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.55, delay: 0.32, ease: EASE_OUT }}
              className="relative max-w-xl"
            >
              <Search className="pointer-events-none absolute left-4 top-1/2 h-4 w-4 -translate-y-1/2 text-[#E0B483]" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Quick search: Central Library, Labs, ATM, Mosque..."
                className="w-full rounded-full border border-[#E0B483]/35 bg-[#FAF6F0]/12 py-3.5 pl-11 pr-10 text-xs sm:text-sm text-[#FAF6F0] placeholder-[#C4B09D] shadow-[inset_0_1px_0_rgba(255,248,240,0.12)] backdrop-blur-md outline-none transition focus:border-[#E0B483] focus:bg-[#1A130E]/75 focus:ring-2 focus:ring-[#E0B483]/30"
              />
              {searchQuery && (
                <button
                  type="button"
                  onClick={() => setSearchQuery('')}
                  aria-label="Clear quick search"
                  className="absolute right-3 top-1/2 -translate-y-1/2 rounded-full p-1 text-[#C4B09D] hover:bg-[#FAF6F0]/15 hover:text-[#FAF6F0] cursor-pointer"
                >
                  <X className="h-3.5 w-3.5" />
                </button>
              )}

              <AnimatePresence>
                {searchResults.length > 0 && (
                  <motion.div
                    initial={{ opacity: 0, y: -6, scale: 0.98 }}
                    animate={{ opacity: 1, y: 0, scale: 1 }}
                    exit={{ opacity: 0, y: -6, scale: 0.98 }}
                    transition={{ duration: 0.16, ease: EASE_OUT }}
                    className="absolute left-0 right-0 top-[calc(100%+8px)] z-30 rounded-2xl border border-[#DFCBB4] bg-[#FFFFFF] p-2 text-[#1F1812] shadow-[0_20px_44px_-8px_rgba(26,19,14,0.45)]"
                  >
                    {searchResults.map((pin) => (
                      <div
                        key={pin.id}
                        className="flex items-center justify-between gap-2 rounded-xl px-3 py-2.5 transition hover:bg-[#FAF7F2]"
                      >
                        <button
                          type="button"
                          onClick={() => {
                            setSearchQuery('');
                            onSelectPin(pin);
                          }}
                          className="min-w-0 flex-1 text-left cursor-pointer"
                        >
                          <p className="truncate font-display text-xs sm:text-sm font-semibold text-[#1F1812]">
                            {pin.name}
                          </p>
                          <p className="truncate text-[11px] text-[#7D7166]">
                            {pin.subTitle}
                          </p>
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setSearchQuery('');
                            onLocatePinOnMap(pin);
                          }}
                          className="inline-flex shrink-0 items-center gap-1 rounded-full border border-[#D3E3FD] bg-[#E8F0FE] px-3 py-1.5 text-[11px] font-semibold text-[#0B57D0] hover:bg-[#D3E3FD] cursor-pointer"
                        >
                          <MapPin className="h-3 w-3" />
                          Route
                        </button>
                      </div>
                    ))}
                  </motion.div>
                )}
              </AnimatePresence>
            </motion.div>
          </div>

          {/* RIGHT COLUMN: REAL-TIME WEBGL 3D ARCHITECTURAL CAMPUS MODEL */}
          <motion.div
            initial={{ opacity: 0, scale: 0.96, y: 12 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            transition={{ duration: 0.65, delay: 0.2, ease: EASE_OUT }}
            className="relative space-y-3"
          >
            <Campus3DModel
              pins={CAMPUS_PINS}
              hasLiveGps={Boolean(userLocation)}
              onLocatePinById={onLocatePinById}
            />

            {/* 3 Telemetry Counters */}
            <div className="grid grid-cols-3 gap-2.5">
              <div className="rounded-xl border border-[#E0B483]/20 bg-[#1A130E]/60 px-3 py-2 text-center backdrop-blur-sm">
                <p className="font-mono text-base font-extrabold text-[#FAF6F0]">
                  {CAMPUS_PINS.length}
                </p>
                <p className="text-[10px] font-semibold uppercase tracking-wider text-[#C4B09D]">
                  Campus Pins
                </p>
              </div>
              <div className="rounded-xl border border-[#E0B483]/20 bg-[#1A130E]/60 px-3 py-2 text-center backdrop-blur-sm">
                <p className="font-mono text-base font-extrabold text-[#34D399]">
                  {SCHEDULE_DEPARTMENTS.length}
                </p>
                <p className="text-[10px] font-semibold uppercase tracking-wider text-[#C4B09D]">
                  Departments
                </p>
              </div>
              <div className="rounded-xl border border-[#E0B483]/20 bg-[#1A130E]/60 px-3 py-2 text-center backdrop-blur-sm">
                <p className="font-mono text-base font-extrabold text-[#E0B483]">
                  7
                </p>
                <p className="text-[10px] font-semibold uppercase tracking-wider text-[#C4B09D]">
                  Bus Routes
                </p>
              </div>
            </div>
          </motion.div>
        </div>
      </section>

      {/* =================================================================== */}
      {/* 2. ONE-TAP POPULAR CAMPUS PINS QUICK-JUMP STRIP                     */}
      {/* =================================================================== */}
      <section aria-label="Popular campus destinations" className="space-y-3">
        <div className="flex items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <Compass className="h-4 w-4 text-[#7C4D2B]" />
            <h2 className="font-display text-xs font-bold uppercase tracking-wider text-[#7C4D2B]">
              Popular Campus Destinations
            </h2>
          </div>
          <button
            type="button"
            onClick={() => onNavigateTab('OUTDOOR_MAP')}
            className="text-xs font-semibold text-[#0B57D0] hover:underline cursor-pointer"
          >
            View all {CAMPUS_PINS.length} pins &rarr;
          </button>
        </div>

        <div className="flex items-center gap-2.5 overflow-x-auto pb-1">
          {QUICK_PIN_ITEMS.map((item, idx) => (
            <motion.button
              key={item.id}
              type="button"
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{
                duration: 0.35,
                delay: 0.05 + idx * 0.045,
                ease: EASE_OUT,
              }}
              whileHover={{ y: -2, scale: 1.03 }}
              whileTap={{ scale: 0.96 }}
              onClick={() => onLocatePinById(item.id)}
              className="nutty-chip group inline-flex shrink-0 items-center gap-2 rounded-full border border-[#E6DDD0] bg-[#FFFFFF] px-3.5 py-2 text-left cursor-pointer hover:border-[#A66B3F] hover:bg-[#FAF7F2]"
            >
              <span className="flex h-6 w-6 items-center justify-center rounded-full bg-[#F6ECE0] text-[#7C4D2B] transition group-hover:bg-[#7C4D2B] group-hover:text-[#FAF6F0]">
                <MapPin className="h-3.5 w-3.5" />
              </span>
              <span className="font-display text-xs font-semibold text-[#1F1812] whitespace-nowrap">
                {item.label}
              </span>
              <span className="rounded-full bg-[#F3EDE4] px-2 py-0.5 font-mono text-[10px] font-semibold text-[#7C4D2B]">
                {item.tag}
              </span>
            </motion.button>
          ))}
        </div>
      </section>

      {/* =================================================================== */}
      {/* 3. NEXT CLASS LIVE PULSE STRIP (WHEN SCHEDULED)                     */}
      {/* =================================================================== */}
      {nextClass && (
        <motion.section
          initial={{ opacity: 0, y: 12 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.45, ease: EASE_OUT }}
          className="nutty-card flex flex-col gap-3 rounded-2xl border border-[#CBE6D3] bg-gradient-to-r from-[#E6F4EA] via-[#F2FBF5] to-[#FFFFFF] px-5 py-4 sm:flex-row sm:items-center sm:justify-between"
        >
          <div className="flex items-start gap-3">
            <span className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#0F9D58] text-white shadow-sm">
              <CalendarDays className="h-4.5 w-4.5" />
            </span>
            <div>
              <p className="font-mono text-[10.5px] font-bold uppercase tracking-wider text-[#137333]">
                Next Scheduled Session • {nextClass.dayName} • {nextClass.timeSlot}
              </p>
              <p className="font-display text-sm sm:text-base font-bold text-[#1F1812]">
                {nextClass.subjectCode}: {nextClass.subjectTitle}
              </p>
              <p className="text-xs text-[#5C5147]">
                {nextClass.roomLabel} • {nextClass.instructor}
              </p>
            </div>
          </div>
          <div className="flex flex-wrap items-center gap-2">
            {nextClass.locationPinId && (
              <motion.button
                type="button"
                whileTap={{ scale: 0.96 }}
                onClick={() => onLocatePinById(nextClass.locationPinId)}
                className="nutty-btn inline-flex items-center gap-1.5 rounded-full bg-[#0F9D58] px-4 py-2 font-display text-xs font-semibold text-white hover:bg-[#137333] cursor-pointer"
              >
                <Navigation className="h-3.5 w-3.5" />
                Route to Class
              </motion.button>
            )}
            <button
              type="button"
              onClick={() => onNavigateTab('SCHEDULE')}
              className="nutty-btn inline-flex items-center gap-1 rounded-full border border-[#CBE6D3] bg-[#FFFFFF] px-3.5 py-2 font-display text-xs font-semibold text-[#137333] hover:bg-[#E6F4EA] cursor-pointer"
            >
              Full Timetable
            </button>
          </div>
        </motion.section>
      )}

      {/* =================================================================== */}
      {/* 4. ASYMMETRIC 1+2 BENTO PORTAL SHOWCASE                             */}
      {/* =================================================================== */}
      <section className="space-y-5">
        <div className="flex flex-col gap-1.5 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="font-mono text-[11px] font-bold uppercase tracking-wider text-[#7C4D2B]">
              Unified Campus Modules
            </p>
            <h2 className="font-display text-2xl sm:text-3xl font-bold tracking-tight text-[#1F1812]">
              Built for everyday campus movement
            </h2>
          </div>
          <p className="text-xs sm:text-sm text-[#5C5147]">
            {Object.keys(BUILDINGS).length} campus blocks •{' '}
            {Object.keys(FLOORS).length} mapped floors • {CAMPUS_PINS.length} GPS pins
          </p>
        </div>

        <div className="grid gap-5 lg:grid-cols-12">
          {/* Primary Spotlight Bento Card: Interactive Campus Atlas */}
          <motion.div
            initial={{ opacity: 0, y: 18 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true, amount: 0.2 }}
            transition={{ duration: 0.48, ease: EASE_OUT }}
            whileHover={{ y: -3 }}
            className="bento-spotlight-blue relative flex flex-col justify-between overflow-hidden rounded-[28px] border border-[#234575] p-6 sm:p-8 text-[#F8FAFC] lg:col-span-7"
          >
            <div className="space-y-4">
              <div className="flex items-center justify-between gap-2">
                <span className="inline-flex items-center gap-1.5 rounded-full border border-[#60A5FA]/35 bg-[#60A5FA]/15 px-3 py-1 font-mono text-[10.5px] font-bold uppercase tracking-wider text-[#BFDBFE]">
                  <Route className="h-3.5 w-3.5" />
                  01 • Live GPS Atlas
                </span>
                <span className="flex h-11 w-11 items-center justify-center rounded-2xl bg-[#60A5FA]/20 text-[#93C5FD] border border-[#60A5FA]/30">
                  <MapIcon className="h-5 w-5" />
                </span>
              </div>

              <h3 className="font-display text-2xl sm:text-3xl font-bold tracking-tight text-white">
                Interactive Campus Map &amp; Shortest-Path Routing
              </h3>

              <p className="max-w-xl text-sm leading-relaxed text-[#CBD5E1]">
                Follow real-time GPS walking paths from your exact location or either
                campus gate to labs, offices, libraries, and spiderfied multi-lab hubs—with
                turn-by-turn headings and distance breakdown.
              </p>

              <div className="flex flex-wrap gap-2 pt-1">
                {[
                  'Live GPS Tracking',
                  'Spiderfy Lab Dispersion',
                  'Gate Fallback Routing',
                  'Shortest Path',
                ].map((tag) => (
                  <span
                    key={tag}
                    className="rounded-full border border-white/15 bg-white/10 px-3 py-1 text-[11px] font-medium text-[#E2E8F0]"
                  >
                    {tag}
                  </span>
                ))}
              </div>
            </div>

            <div className="mt-7 flex flex-wrap items-center justify-between gap-3 border-t border-white/15 pt-5">
              <motion.button
                type="button"
                whileHover={{ scale: 1.03 }}
                whileTap={{ scale: 0.96 }}
                transition={SPRING_TACTILE}
                onClick={() => onNavigateTab('OUTDOOR_MAP')}
                className="inline-flex items-center gap-2 rounded-full bg-[#FFFFFF] px-5 py-2.5 font-display text-xs sm:text-sm font-bold text-[#0B57D0] shadow-md hover:bg-[#E8F0FE] cursor-pointer"
              >
                <Navigation className="h-4 w-4" />
                <span>Open Interactive Map</span>
                <ArrowRight className="h-4 w-4" />
              </motion.button>
              <span className="font-mono text-[11px] text-[#93C5FD]">
                {CAMPUS_PINS.length} pinned coordinates
              </span>
            </div>
          </motion.div>

          {/* Stacked Secondary Modules (Right Column on Desktop) */}
          <div className="grid gap-5 lg:col-span-5">
            {/* Module 2: Academic Timetable */}
            <motion.div
              initial={{ opacity: 0, y: 18 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.45, delay: 0.08, ease: EASE_OUT }}
              onClick={() => onNavigateTab('SCHEDULE')}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault();
                  onNavigateTab('SCHEDULE');
                }
              }}
              className="nutty-card nutty-card-interactive group flex flex-col justify-between rounded-[24px] border border-[#E6DDD0] bg-[#FFFFFF] p-6 cursor-pointer"
            >
              <div className="space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <span className="rounded-full bg-[#E6F4EA] px-2.5 py-1 font-mono text-[10px] font-bold uppercase tracking-wider text-[#137333]">
                    02 • Academic Schedule
                  </span>
                  <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#E6F4EA] text-[#137333]">
                    <CalendarDays className="h-5 w-5" />
                  </div>
                </div>
                <h3 className="font-display text-lg font-bold text-[#1F1812]">
                  Department Timetables
                </h3>
                <p className="text-xs sm:text-sm leading-relaxed text-[#5C5147]">
                  Weekly lectures and lab sessions across {SCHEDULE_DEPARTMENTS.length}{' '}
                  departments with instructor names and one-tap GPS block routing.
                </p>
              </div>
              <div className="mt-4 inline-flex items-center gap-1.5 font-display text-xs font-semibold text-[#137333] group-hover:translate-x-1 transition-transform">
                <span>View Timetable</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </div>
            </motion.div>

            {/* Module 3: Bus & Coaster Timings */}
            <motion.div
              initial={{ opacity: 0, y: 18 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.45, delay: 0.16, ease: EASE_OUT }}
              onClick={onOpenBusTimings}
              role="button"
              tabIndex={0}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault();
                  onOpenBusTimings();
                }
              }}
              className="nutty-card nutty-card-interactive group flex flex-col justify-between rounded-[24px] border border-[#E6DDD0] bg-[#FFFFFF] p-6 cursor-pointer"
            >
              <div className="space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <span className="rounded-full bg-[#F6ECE0] px-2.5 py-1 font-mono text-[10px] font-bold uppercase tracking-wider text-[#7C4D2B]">
                    03 • City Transit Fleet
                  </span>
                  <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-[#F6ECE0] text-[#7C4D2B]">
                    <Bus className="h-5 w-5" />
                  </div>
                </div>
                <h3 className="font-display text-lg font-bold text-[#1F1812]">
                  Bus &amp; Coaster Timetables (7)
                </h3>
                <p className="text-xs sm:text-sm leading-relaxed text-[#5C5147]">
                  Morning pick-up timings across Khairpur, Hingorja, Sukkur, Chondko,
                  Sobhodero &amp; Thari Mirwah with driver contacts.
                </p>
              </div>
              <div className="mt-4 inline-flex items-center gap-1.5 font-display text-xs font-semibold text-[#7C4D2B] group-hover:translate-x-1 transition-transform">
                <span>View All 7 Routes</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </div>
            </motion.div>
          </div>
        </div>
      </section>

      {/* =================================================================== */}
      {/* 5. ARCHITECTURAL CAMPUS GROUNDS OVERVIEW                            */}
      {/* =================================================================== */}
      <section className="space-y-5">
        <div className="flex flex-col gap-1 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="font-mono text-[11px] font-bold uppercase tracking-wider text-[#7C4D2B]">
              Campus Grounds Architecture
            </p>
            <h2 className="font-display text-2xl font-bold tracking-tight text-[#1F1812]">
              Three core corridors across Khairpur Mirs
            </h2>
          </div>
          <span className="inline-flex items-center gap-1.5 text-xs font-medium text-[#5C5147]">
            <Compass className="h-4 w-4 text-[#0B57D0]" />
            Divided centrally by the Campus Spine Road
          </span>
        </div>

        <div className="grid gap-5 md:grid-cols-3">
          {campusZones.map((zone, idx) => (
            <motion.div
              key={zone.title}
              initial={{ opacity: 0, y: 18 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, amount: 0.2 }}
              transition={{ duration: 0.44, delay: idx * 0.08, ease: EASE_OUT }}
              className="nutty-card nutty-card-interactive flex flex-col justify-between rounded-2xl border border-[#E6DDD0] bg-[#FFFFFF] p-5"
            >
              <div className="space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <span
                    className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-[11px] font-semibold ${zone.badgeTone}`}
                  >
                    <span className={`h-1.5 w-1.5 rounded-full ${zone.accentDot}`} />
                    {zone.badge}
                  </span>
                  <span className="font-mono text-xs font-bold text-[#C4B09D]">
                    {zone.index}
                  </span>
                </div>
                <h3 className="font-display text-lg font-bold text-[#1F1812]">
                  {zone.title}
                </h3>
                <p className="text-xs sm:text-sm leading-relaxed text-[#5C5147]">
                  {zone.summary}
                </p>
              </div>
              <button
                type="button"
                onClick={zone.onClick}
                className="mt-5 inline-flex items-center gap-1.5 font-display text-xs font-semibold text-[#1F1812] hover:text-[#0B57D0] cursor-pointer"
              >
                <MapPin className="h-3.5 w-3.5 text-[#7C4D2B]" />
                <span>{zone.cta}</span>
                <ArrowRight className="h-3.5 w-3.5" />
              </button>
            </motion.div>
          ))}
        </div>
      </section>

      {/* =================================================================== */}
      {/* 6. TEAM TERMINATOR CREDITS FOOTER SHOWCASE                          */}
      {/* =================================================================== */}
      <motion.section
        initial={{ opacity: 0, y: 18 }}
        whileInView={{ opacity: 1, y: 0 }}
        viewport={{ once: true, amount: 0.2 }}
        transition={{ duration: 0.45, ease: EASE_OUT }}
        className="hero-espresso-stage relative overflow-hidden rounded-[28px] border border-[#4A3626] p-6 sm:p-8 text-[#FAF6F0]"
      >
        <div
          aria-hidden="true"
          className="topo-grid-dark pointer-events-none absolute inset-0 opacity-40"
        />
        <div className="relative flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-start gap-4">
            <div className="h-14 w-14 shrink-0 overflow-hidden rounded-full border-2 border-[#E0B483] bg-[#1A130E] shadow-[0_8px_22px_-4px_rgba(224,180,131,0.35)]">
              <img
                src="/bbsutsd-logo.png"
                alt="BBSUTSD Signature Emblem"
                className="h-full w-full object-cover"
              />
            </div>
            <div className="space-y-1.5">
              <div className="inline-flex items-center gap-1.5 rounded-full border border-[#E0B483]/35 bg-[#FAF6F0]/10 px-2.5 py-0.5 font-mono text-[10px] font-bold uppercase tracking-wider text-[#E0B483]">
                <Code2 className="h-3 w-3" />
                <span>Crafted By Team Terminator</span>
              </div>
              <h3 className="font-display text-lg sm:text-xl font-bold text-[#FAF6F0]">
                BBSUTSD Khairpur Mirs Engineering Team
              </h3>
              <p className="text-xs sm:text-sm text-[#D7C7B7]">
                Designed with live GPS campus navigation, spiderfied pin dispersion, and
                student transit support.
              </p>
            </div>
          </div>

          <div className="flex flex-wrap gap-2 sm:max-w-md sm:justify-end">
            {DEV_TEAM.map((member) => (
              <motion.span
                key={member}
                whileHover={{ y: -2, scale: 1.03 }}
                transition={SPRING_TACTILE}
                className="inline-flex items-center gap-1.5 rounded-full border border-[#E0B483]/30 bg-[#FAF6F0]/10 px-3.5 py-1.5 text-xs font-semibold text-[#FAF6F0] backdrop-blur-sm"
              >
                <Users className="h-3 w-3 text-[#E0B483]" />
                <span>{member}</span>
              </motion.span>
            ))}
          </div>
        </div>
      </motion.section>
    </div>
  );
}
