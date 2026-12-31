/// <reference types="vite/client" />
import { useEffect, useMemo, useRef, useState, type FormEvent } from 'react';
import { AnimatePresence, motion } from 'motion/react';
import {
  Bus,
  KeyRound,
  MapPin,
  RefreshCw,
  Send,
  Sparkles,
  Trash2,
  X,
} from 'lucide-react';
import {
  ACADEMIC_RESOURCES,
  BUILDINGS,
  BUS_POINT_ROUTES,
  CAMPUS_NOTICES,
  CAMPUS_PINS,
  CLASS_SCHEDULES,
  FACULTY_MEMBERS,
} from '../data/campusData';
import type { CampusPin } from '../types/campus';

interface CampusChatbotProps {
  isOpen: boolean;
  onToggle: () => void;
  onClose: () => void;
  onLocatePin: (pin: CampusPin) => void;
  onOpenBusTimings: () => void;
}

interface ChatMessage {
  id: string;
  role: 'user' | 'model';
  text: string;
  suggestedPins?: CampusPin[];
  mentionsBuses?: boolean;
}

const KEY_STORAGE = 'bbsutsd.gemini.web_key.v1';
const SPRING_TACTILE = { type: 'spring' as const, stiffness: 360, damping: 24 };

const STARTER_PROMPTS = [
  'What is the CGPA & attendance rule at BBSUTSD?',
  'How do freshmen get ID card, library & CMS access?',
  'Bus 03 Sukkur timing & stops batao',
  'Electronics & Computer Lab kahan hai?',
];

function buildCampusSystemInstruction(): string {
  const pinsSummary = CAMPUS_PINS.map(
    (p) =>
      `- ${p.name} (${BUILDINGS[p.building].displayName}, Room: ${p.roomNumber}, Lat/Lng: ${p.latitude},${p.longitude}): ${p.subTitle}. Guide: ${p.outdoorGuide}`
  ).join('\n');

  const busesSummary = BUS_POINT_ROUTES.map(
    (b) =>
      `- Point #${b.pointNumber} (${b.busTitle} / ${b.busNumber}): ${b.corridorSummary}. Departs ${b.morningStartTime}, arrives campus ${b.campusArrivalTime}, departs afternoon ${b.afternoonDepartureTime}. Incharge: ${b.driverOrIncharge} (${b.contactPhone}).`
  ).join('\n');

  const schedulesSummary = CLASS_SCHEDULES.map(
    (s) =>
      `- ${s.deptCode} Sem ${s.semester} Sec ${s.section} | ${s.dayName} ${s.timeSlot}: ${s.subjectCode} ${s.subjectTitle} (${s.instructor}) @ ${s.roomLabel}${s.isLab ? ' [LAB]' : ''}`
  ).join('\n');

  const resourcesSummary = ACADEMIC_RESOURCES.map(
    (r) =>
      `- ${r.title} [${r.category}]: ${r.description} Details: ${r.details.replace(/\n/g, ' ')}`
  ).join('\n');

  const facultySummary = FACULTY_MEMBERS.map(
    (f) =>
      `- ${f.name} — ${f.designation}, ${f.department} | ${f.roomName} | ${f.email} (${f.phoneExt})`
  ).join('\n');

  const noticesSummary = CAMPUS_NOTICES.map(
    (n) => `- [${n.date} | ${n.category}] ${n.title}: ${n.summary}`
  ).join('\n');

  return [
    'You are BBSUTSD Campus Copilot — the comprehensive AI assistant for The Benazir Bhutto Shaheed University of Technology & Skill Development (BBS-UTECH), Khairpur Mirs.',
    'Respond warmly and concisely in whichever language the user writes (English, Roman Urdu, or Urdu).',
    'You are NOT limited to the campus map and buses! Answer ANYTHING relevant to BBSUTSD Khairpur Mirs and university student life: admissions, departments, degree programs, study tips, engineering/technology concepts, FYP ideas, attendance rules (75% rule), CGPA/grading, scholarships, CMS/LMS portal help, freshman onboarding, faculty, notices, class schedules, exams, campus directions, and bus routes.',
    'Prefer the official dataset below for specific campus rooms, timetables, buses, faculty, and notices. For broader university questions not explicitly in the dataset (e.g., latest fee figures or admission deadlines), give a helpful answer using general knowledge and suggest verifying official dates/fees at bbsutsd.edu.pk or info@bbsutsd.edu.pk.',
    'App creators: Team Terminator (Syed Sufiyan Ali, Atif Ubed Soomro, Bilal Abbasi, Arham Qureshi).',
    '',
    `Official Campus Pins (${CAMPUS_PINS.length}):`,
    pinsSummary,
    '',
    `Class Schedules (${CLASS_SCHEDULES.length}):`,
    schedulesSummary,
    '',
    `Official Bus & Coaster Routes (${BUS_POINT_ROUTES.length}):`,
    busesSummary,
    '',
    'University Guides, Policies & Portals:',
    resourcesSummary,
    '',
    'Faculty & Admin Directory:',
    facultySummary,
    '',
    'Campus Notices:',
    noticesSummary,
  ].join('\n');
}

function extractMentionedPins(reply: string): CampusPin[] {
  const lower = reply.toLowerCase();
  return CAMPUS_PINS.filter((pin) => {
    const label = pin.mapLabel.toLowerCase();
    const name = pin.name.toLowerCase();
    return (
      (label.length >= 4 && lower.includes(label)) ||
      (name.length >= 6 && lower.includes(name))
    );
  }).slice(0, 3);
}

function checkMentionsBuses(reply: string): boolean {
  const lower = reply.toLowerCase();
  return (
    lower.includes('bus') ||
    lower.includes('coaster') ||
    lower.includes('hino') ||
    lower.includes('point')
  );
}

export function CampusChatbot({
  isOpen,
  onToggle,
  onClose,
  onLocatePin,
  onOpenBusTimings,
}: CampusChatbotProps) {
  const envKey = (import.meta.env.VITE_GEMINI_API_KEY as string | undefined)?.trim() || '';
  const [storedKey, setStoredKey] = useState<string>(() => {
    try {
      return localStorage.getItem(KEY_STORAGE) || '';
    } catch {
      return '';
    }
  });
  const [keyDraft, setKeyDraft] = useState('');
  const activeKey = envKey || storedKey;

  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [inputDraft, setInputDraft] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);
  const [lastFailedPrompt, setLastFailedPrompt] = useState<string | null>(null);
  const scrollEndRef = useRef<HTMLDivElement | null>(null);

  const systemPrompt = useMemo(() => buildCampusSystemInstruction(), []);

  useEffect(() => {
    scrollEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isLoading, isOpen]);

  const saveApiKey = (e: FormEvent) => {
    e.preventDefault();
    const trimmed = keyDraft.trim();
    if (!trimmed) return;
    try {
      localStorage.setItem(KEY_STORAGE, trimmed);
    } catch {
      // ignore storage quota errors
    }
    setStoredKey(trimmed);
    setKeyDraft('');
    setErrorMessage(null);
  };

  const clearApiKey = () => {
    try {
      localStorage.removeItem(KEY_STORAGE);
    } catch {
      // ignore
    }
    setStoredKey('');
  };

  const callGeminiApi = async (
    historyMsgs: ChatMessage[],
    userPrompt: string,
    key: string
  ): Promise<string> => {
    const models = ['gemini-4-hydrogen', 'gemini-3.5-flash-lite'];
    const contents = [
      ...historyMsgs.map((m) => ({
        role: m.role,
        parts: [{ text: m.text }],
      })),
      { role: 'user', parts: [{ text: userPrompt }] },
    ];

    let lastErr: Error | null = null;
    for (const model of models) {
      const controller = new AbortController();
      const timer = window.setTimeout(() => controller.abort(), 25000);
      try {
        const res = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=${encodeURIComponent(key)}`,
          {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            signal: controller.signal,
            body: JSON.stringify({
              systemInstruction: { parts: [{ text: systemPrompt }] },
              contents,
              generationConfig: { temperature: 0.5 },
            }),
          }
        );
        window.clearTimeout(timer);
        if (!res.ok) {
          const errBody = await res.json().catch(() => ({}));
          const apiMsg =
            errBody?.error?.message || `Gemini request failed (${res.status})`;
          if (res.status === 401 || res.status === 403 || res.status === 400) {
            throw new Error(apiMsg);
          }
          lastErr = new Error(apiMsg);
          continue;
        }
        const data = await res.json();
        const text =
          data?.candidates?.[0]?.content?.parts
            ?.map((part: { text?: string }) => part.text || '')
            .join('')
            .trim() || '';
        if (!text) {
          throw new Error('Gemini returned an empty response.');
        }
        return text;
      } catch (err) {
        window.clearTimeout(timer);
        lastErr = err instanceof Error ? err : new Error('Failed to reach Gemini.');
        if (lastErr.name === 'AbortError') {
          lastErr = new Error('Request timed out. Please try again.');
          continue;
        }
        // Only try fallback on transient / network issues
        if (
          lastErr.message.includes('API key') ||
          lastErr.message.includes('PERMISSION_DENIED')
        ) {
          throw lastErr;
        }
      }
    }
    throw lastErr || new Error('Unable to reach Gemini right now.');
  };

  const sendMessage = async (rawText: string) => {
    const trimmed = rawText.trim();
    if (!trimmed || isLoading || !activeKey) return;

    setErrorMessage(null);
    setLastFailedPrompt(trimmed);
    const snapshot = messages;
    const userMsg: ChatMessage = {
      id: `user_${Date.now()}`,
      role: 'user',
      text: trimmed,
    };
    setMessages((prev) => [...prev, userMsg]);
    setInputDraft('');
    setIsLoading(true);

    try {
      const reply = await callGeminiApi(snapshot, trimmed, activeKey);
      const aiMsg: ChatMessage = {
        id: `model_${Date.now()}`,
        role: 'model',
        text: reply,
        suggestedPins: extractMentionedPins(reply),
        mentionsBuses: checkMentionsBuses(reply),
      };
      setMessages((prev) => [...prev, aiMsg]);
      setLastFailedPrompt(null);
    } catch (err) {
      setErrorMessage(
        err instanceof Error ? err.message : 'Unable to reach Gemini.'
      );
    } finally {
      setIsLoading(false);
    }
  };

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault();
    void sendMessage(inputDraft);
  };

  return (
    <>
      {/* Floating AI Assistant Orb Button */}
      <motion.button
        type="button"
        onClick={onToggle}
        whileHover={{ scale: 1.05, y: -2 }}
        whileTap={{ scale: 0.95 }}
        transition={SPRING_TACTILE}
        aria-label="Open Gemini Campus Assistant"
        className="fixed bottom-20 right-4 z-45 lg:bottom-6 lg:right-6 inline-flex items-center gap-2 rounded-full border border-[#E0B483]/50 bg-[#1A130E] px-4 py-3 font-display text-xs sm:text-sm font-bold text-[#E0B483] shadow-[0_14px_32px_-6px_rgba(26,19,14,0.55)] hover:bg-[#281D15] cursor-pointer"
      >
        <span className="relative flex h-2.5 w-2.5">
          <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-[#34D399] opacity-75" />
          <span className="relative inline-flex h-2.5 w-2.5 rounded-full bg-[#34D399]" />
        </span>
        <Sparkles className="h-4 w-4 text-[#E0B483]" />
        <span>Ask AI</span>
      </motion.button>

      {/* Slide-Over Espresso & Porcelain AI Chatbot Drawer */}
      <AnimatePresence>
        {isOpen && (
          <>
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={onClose}
              className="fixed inset-0 z-50 bg-[#1A130E]/45 backdrop-blur-xs"
            />
            <motion.aside
              initial={{ opacity: 0, y: 28, scale: 0.97 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, y: 24, scale: 0.97 }}
              transition={SPRING_TACTILE}
              aria-label="Gemini Campus Assistant Chatbot"
              className="fixed bottom-3 right-3 left-3 sm:left-auto sm:bottom-6 sm:right-6 z-50 flex h-[82vh] max-h-[680px] sm:w-[420px] flex-col overflow-hidden rounded-[28px] border border-[#E6DDD0] bg-[#FAF7F2] shadow-[0_28px_70px_-14px_rgba(26,19,14,0.5)]"
            >
              {/* Header */}
              <div className="hero-espresso-stage flex items-center justify-between gap-2 border-b border-[#4A3626] px-4 py-3.5 text-[#FAF6F0]">
                <div className="flex items-center gap-2.5">
                  <div className="h-9 w-9 overflow-hidden rounded-full border border-[#E0B483] bg-[#1A130E]">
                    <img
                      src="/bbsutsd-logo.png"
                      alt="BBSUTSD Emblem"
                      className="h-full w-full object-cover"
                    />
                  </div>
                  <div>
                    <div className="flex items-center gap-1.5">
                      <span className="h-2 w-2 rounded-full bg-[#34D399]" />
                      <span className="font-mono text-[9.5px] font-bold uppercase tracking-wider text-[#E0B483]">
                        Gemini • Campus Copilot
                      </span>
                    </div>
                    <p className="font-display text-sm font-bold text-[#FAF6F0]">
                      BBSUTSD Smart Assistant
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-1">
                  {messages.length > 0 && (
                    <button
                      type="button"
                      onClick={() => {
                        setMessages([]);
                        setErrorMessage(null);
                      }}
                      title="Clear conversation"
                      className="rounded-full p-2 text-[#C4B09D] hover:bg-white/10 hover:text-[#FAF6F0] cursor-pointer"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={onClose}
                    aria-label="Close AI assistant"
                    className="rounded-full p-2 text-[#C4B09D] hover:bg-white/10 hover:text-[#FAF6F0] cursor-pointer"
                  >
                    <X className="h-4 w-4" />
                  </button>
                </div>
              </div>

              {/* Body */}
              <div className="flex-1 space-y-3 overflow-y-auto p-4">
                {!activeKey ? (
                  <div className="rounded-2xl border border-[#DFCBB4] bg-[#FFFFFF] p-4 space-y-3 shadow-xs">
                    <div className="flex items-center gap-2 text-[#7C4D2B]">
                      <KeyRound className="h-4 w-4" />
                      <h3 className="font-display text-sm font-bold text-[#1F1812]">
                        Connect Gemini for Web Chat
                      </h3>
                    </div>
                    <p className="text-xs leading-relaxed text-[#5C5147]">
                      The Android APK connects automatically via Firebase AI Logic. To chat
                      directly from this Web browser, paste a Gemini API key below (saved
                      only in your browser):
                    </p>
                    <form onSubmit={saveApiKey} className="space-y-2">
                      <input
                        type="password"
                        value={keyDraft}
                        onChange={(e) => setKeyDraft(e.target.value)}
                        placeholder="Paste Gemini API key (AIza...)"
                        className="w-full rounded-xl border border-[#DFCBB4] bg-[#FAF7F2] px-3 py-2 text-xs text-[#1F1812] outline-none focus:border-[#7C4D2B]"
                      />
                      <button
                        type="submit"
                        disabled={!keyDraft.trim()}
                        className="nutty-btn w-full rounded-full bg-[#1A130E] py-2 font-display text-xs font-bold text-[#E0B483] disabled:opacity-40 cursor-pointer"
                      >
                        Activate Web Assistant
                      </button>
                    </form>
                  </div>
                ) : (
                  <>
                    {messages.length === 0 && (
                      <div className="space-y-2.5">
                        <div className="rounded-2xl border border-[#E6DDD0] bg-[#FFFFFF] p-3.5 shadow-xs">
                          <p className="font-display text-sm font-bold text-[#1F1812]">
                            Assalam-o-Alaikum! How can I guide you?
                          </p>
                          <p className="mt-1 text-xs leading-relaxed text-[#5C5147]">
                            Ask in English or Roman Urdu about anything at BBSUTSD — admissions,
                            CGPA &amp; exams, scholarships, CMS portal, faculty, classes, study tips,
                            campus directions, or bus routes.
                          </p>
                        </div>
                        <p className="font-mono text-[10px] font-bold uppercase tracking-wider text-[#7C4D2B]">
                          Quick Prompts
                        </p>
                        <div className="space-y-1.5">
                          {STARTER_PROMPTS.map((prompt) => (
                            <button
                              key={prompt}
                              type="button"
                              onClick={() => void sendMessage(prompt)}
                              className="nutty-chip flex w-full items-center gap-2 rounded-xl border border-[#E6DDD0] bg-[#FFFFFF] px-3 py-2.5 text-left text-xs font-medium text-[#1F1812] hover:border-[#A66B3F] cursor-pointer"
                            >
                              <Sparkles className="h-3.5 w-3.5 shrink-0 text-[#7C4D2B]" />
                              <span>{prompt}</span>
                            </button>
                          ))}
                        </div>
                      </div>
                    )}

                    {messages.map((msg) => (
                      <div
                        key={msg.id}
                        className={`flex ${
                          msg.role === 'user' ? 'justify-end' : 'justify-start'
                        }`}
                      >
                        {msg.role === 'user' ? (
                          <div className="max-w-[85%] rounded-2xl rounded-br-sm border border-[#4A3626] bg-[#281D15] px-3.5 py-2.5 text-xs leading-relaxed text-[#FAF6F0]">
                            {msg.text}
                          </div>
                        ) : (
                          <div className="max-w-[92%] space-y-2 rounded-2xl rounded-bl-sm border border-[#E6DDD0] bg-[#FFFFFF] px-3.5 py-3 text-xs leading-relaxed text-[#1F1812] shadow-xs">
                            <p className="whitespace-pre-wrap">{msg.text}</p>
                            {(msg.suggestedPins?.length || msg.mentionsBuses) && (
                              <div className="flex flex-wrap gap-1.5 pt-1">
                                {msg.suggestedPins?.map((pin) => (
                                  <button
                                    key={pin.id}
                                    type="button"
                                    onClick={() => {
                                      onClose();
                                      onLocatePin(pin);
                                    }}
                                    className="inline-flex items-center gap-1 rounded-full border border-[#D3E3FD] bg-[#E8F0FE] px-2.5 py-1 text-[11px] font-semibold text-[#0B57D0] hover:bg-[#D3E3FD] cursor-pointer"
                                  >
                                    <MapPin className="h-3 w-3" />
                                    {pin.mapLabel || pin.name}
                                  </button>
                                ))}
                                {msg.mentionsBuses && (
                                  <button
                                    type="button"
                                    onClick={() => {
                                      onClose();
                                      onOpenBusTimings();
                                    }}
                                    className="inline-flex items-center gap-1 rounded-full border border-[#DFCBB4] bg-[#F6ECE0] px-2.5 py-1 text-[11px] font-semibold text-[#7C4D2B] hover:bg-[#EAD8C3] cursor-pointer"
                                  >
                                    <Bus className="h-3 w-3" />
                                    Bus Fleet
                                  </button>
                                )}
                              </div>
                            )}
                          </div>
                        )}
                      </div>
                    ))}

                    {isLoading && (
                      <div className="inline-flex items-center gap-2 rounded-2xl border border-[#E6DDD0] bg-[#FFFFFF] px-3.5 py-2.5 text-xs text-[#5C5147]">
                        <Sparkles className="h-3.5 w-3.5 animate-spin text-[#7C4D2B]" />
                        <span>Gemini is checking BBSUTSD guide...</span>
                      </div>
                    )}

                    {errorMessage && (
                      <div className="rounded-2xl border border-[#F2B8B5] bg-[#FCE8E6] p-3 text-xs text-[#B3261E] space-y-2">
                        <p className="font-semibold">{errorMessage}</p>
                        <div className="flex items-center gap-2">
                          {lastFailedPrompt && (
                            <button
                              type="button"
                              onClick={() => void sendMessage(lastFailedPrompt)}
                              className="inline-flex items-center gap-1 rounded-full bg-[#B3261E] px-3 py-1 font-semibold text-white cursor-pointer"
                            >
                              <RefreshCw className="h-3 w-3" />
                              Retry
                            </button>
                          )}
                          {!envKey && (
                            <button
                              type="button"
                              onClick={clearApiKey}
                              className="underline cursor-pointer"
                            >
                              Change Key
                            </button>
                          )}
                        </div>
                      </div>
                    )}
                    <div ref={scrollEndRef} />
                  </>
                )}
              </div>

              {/* Composer */}
              {activeKey && (
                <form
                  onSubmit={handleSubmit}
                  className="flex items-center gap-2 border-t border-[#E6DDD0] bg-[#FFFFFF] px-3 py-2.5"
                >
                  <input
                    type="text"
                    value={inputDraft}
                    onChange={(e) => setInputDraft(e.target.value)}
                    placeholder="Ask anything about BBSUTSD..."
                    className="flex-1 rounded-full border border-[#DFCBB4] bg-[#FAF7F2] px-4 py-2.5 text-xs text-[#1F1812] placeholder-[#7D7166] outline-none focus:border-[#7C4D2B]"
                  />
                  <motion.button
                    type="submit"
                    disabled={!inputDraft.trim() || isLoading}
                    whileTap={{ scale: 0.94 }}
                    aria-label="Send message"
                    className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-[#E0B483] text-[#1A130E] shadow-xs disabled:opacity-40 cursor-pointer"
                  >
                    <Send className="h-4 w-4" />
                  </motion.button>
                </form>
              )}
            </motion.aside>
          </>
        )}
      </AnimatePresence>
    </>
  );
}
