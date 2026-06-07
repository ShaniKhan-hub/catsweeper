import React, { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { useGame } from '../context/GameContext';
import ThemeBadge from '../components/ThemeBadge';

export default function ThemesPage() {
  const { themes, profile, setActiveTheme, refreshThemes } = useGame();
  useEffect(() => { refreshThemes(); }, [refreshThemes]);

  return (
    <div className="relative z-10 min-h-screen px-4 py-6 max-w-3xl mx-auto">
      <Link to="/" className="pill mb-4 inline-flex"><ArrowLeft className="w-4 h-4"/>Menu</Link>
      <h1 className="header-title text-4xl text-cocoa mb-2">Themes</h1>
      <p className="text-warmgray mb-6">Equip a cat. Unlock more by winning games.</p>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
        {(themes?.catalog || []).map(t => {
          const unlocked = (themes?.unlocked || []).includes(t.id);
          const active = profile?.activeTheme === t.id;
          return (
            <div key={t.id}>
              <ThemeBadge
                id={t.id}
                label={t.displayName}
                locked={!unlocked}
                active={active}
                onSelect={() => unlocked && setActiveTheme(t.id)}
              />
              {!unlocked && (
                <div className="text-xs text-warmgray mt-1 px-2">🔒 {t.unlockHint}</div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
