import React from 'react';
import { themeAccent } from '../utils/format';

export default function ThemeBadge({ id, label, locked = false, active = false, onSelect }) {
  const accent = themeAccent(id);
  return (
    <button
      onClick={onSelect}
      disabled={locked}
      className={`relative group rounded-3xl p-4 text-left transition-all
                  ${locked ? 'opacity-60 cursor-not-allowed' : 'hover:-translate-y-1'}
                  ${active ? 'ring-2 ring-cocoa shadow-cozy' : 'shadow-soft'}
                  bg-white/70 border border-cocoa/10`}
    >
      <div className="flex items-center gap-3">
        <div className="w-12 h-12 rounded-2xl flex items-center justify-center"
             style={{ background: accent }}>
          <span className="text-2xl">🐱</span>
        </div>
        <div>
          <div className="font-display font-bold text-cocoa">{label}</div>
          <div className="text-xs text-warmgray">{locked ? 'Locked' : (active ? 'Equipped' : 'Tap to equip')}</div>
        </div>
      </div>
    </button>
  );
}
