import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Volume2, VolumeX, User } from 'lucide-react';
import { useGame } from '../context/GameContext';
import ButtonPaw from '../components/ButtonPaw';

export default function SettingsPage() {
  const { settings, updateSettings, profile, renamePlayer } = useGame();
  const [name, setName] = useState(profile?.name || '');

  return (
    <div className="relative z-10 min-h-screen px-4 py-6 max-w-xl mx-auto">
      <Link to="/" className="pill mb-4 inline-flex"><ArrowLeft className="w-4 h-4"/>Menu</Link>
      <h1 className="header-title text-4xl text-cocoa mb-6">Settings</h1>

      <section className="glass-card p-5 space-y-4">
        <h2 className="font-display font-bold text-xl text-cocoa flex items-center gap-2">
          <User className="w-5 h-5 text-terracotta"/>Profile
        </h2>
        <div className="flex gap-2">
          <input
            value={name} onChange={(e) => setName(e.target.value)}
            placeholder="Cat name"
            className="flex-1 rounded-2xl border border-cocoa/15 bg-white/80 px-4 py-2 outline-none focus:border-terracotta"
          />
          <ButtonPaw variant="primary" onClick={() => renamePlayer(name)}>Save</ButtonPaw>
        </div>
        <div className="text-xs text-warmgray">Your player ID is private and stays on this device.</div>
      </section>

      <section className="glass-card p-5 mt-4 space-y-4">
        <h2 className="font-display font-bold text-xl text-cocoa flex items-center gap-2">
          {settings.muted ? <VolumeX className="w-5 h-5 text-terracotta"/> : <Volume2 className="w-5 h-5 text-terracotta"/>}
          Sound
        </h2>
        <Toggle label="Muted" value={settings.muted} onChange={(v) => updateSettings({ muted: v })}/>
        <div>
          <div className="text-sm text-warmgray mb-1">Volume</div>
          <input type="range" min="0" max="1" step="0.05" value={settings.volume}
                 onChange={(e) => updateSettings({ volume: parseFloat(e.target.value) })}
                 className="w-full accent-terracotta"/>
        </div>
      </section>

      <section className="glass-card p-5 mt-4 space-y-4">
        <h2 className="font-display font-bold text-xl text-cocoa">Accessibility</h2>
        <Toggle
          label="Reduce motion"
          hint="Tone down animations"
          value={settings.reduceMotion}
          onChange={(v) => updateSettings({ reduceMotion: v })}
        />
        <Toggle
          label="Haptic feedback"
          hint="Mobile vibration on long-press flag"
          value={settings.hapticEnabled}
          onChange={(v) => updateSettings({ hapticEnabled: v })}
        />
      </section>
    </div>
  );
}

function Toggle({ label, hint, value, onChange }) {
  return (
    <button type="button" onClick={() => onChange(!value)}
            className="w-full flex items-center gap-3 rounded-2xl border border-cocoa/10 bg-white/70 p-3 hover:bg-cream">
      <div className={`w-11 h-7 rounded-full p-0.5 transition-colors ${value ? 'bg-terracotta' : 'bg-cocoa/15'}`}>
        <div className={`w-6 h-6 bg-cream rounded-full shadow-soft transition-transform ${value ? 'translate-x-4' : 'translate-x-0'}`}/>
      </div>
      <div className="text-left">
        <div className="font-semibold text-cocoa text-sm">{label}</div>
        {hint && <div className="text-xs text-warmgray">{hint}</div>}
      </div>
    </button>
  );
}
