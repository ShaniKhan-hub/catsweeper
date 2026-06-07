import React, { useMemo } from 'react';

/** Decorative drifting paw prints. Pure CSS animation; no JS per-frame work. */
export default function ParticleField({ count = 14 }) {
  const paws = useMemo(() => {
    return Array.from({ length: count }, (_, i) => ({
      id: i,
      left: Math.random() * 100,
      delay: Math.random() * -14,
      duration: 12 + Math.random() * 14,
      size: 14 + Math.random() * 22,
      opacity: 0.06 + Math.random() * 0.10,
      rot: Math.random() * 60 - 30
    }));
  }, [count]);

  return (
    <div className="pointer-events-none fixed inset-0 overflow-hidden z-0" aria-hidden>
      {paws.map(p => (
        <div
          key={p.id}
          className="absolute bottom-[-40px] animate-paw-drift"
          style={{
            left: `${p.left}%`,
            animationDelay: `${p.delay}s`,
            animationDuration: `${p.duration}s`,
            opacity: p.opacity,
            transform: `rotate(${p.rot}deg)`
          }}
        >
          <Paw size={p.size} />
        </div>
      ))}
    </div>
  );
}

function Paw({ size = 24 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 64 64" fill="currentColor"
         className="text-cocoa">
      <ellipse cx="32" cy="42" rx="14" ry="11"/>
      <ellipse cx="14" cy="26" rx="6" ry="8"/>
      <ellipse cx="26" cy="16" rx="6" ry="8"/>
      <ellipse cx="38" cy="16" rx="6" ry="8"/>
      <ellipse cx="50" cy="26" rx="6" ry="8"/>
    </svg>
  );
}
