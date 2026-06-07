import React, { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Trophy } from 'lucide-react';
import { useGame } from '../context/GameContext';
import { formatSeconds, difficultyLabel } from '../utils/format';

export default function StatsPage() {
  const { stats, achievements, refreshStats, refreshAchievements } = useGame();

  useEffect(() => { refreshStats(); refreshAchievements(); }, [refreshStats, refreshAchievements]);

  return (
    <div className="relative z-10 min-h-screen px-4 py-6 max-w-3xl mx-auto">
      <Link to="/" className="pill mb-4 inline-flex"><ArrowLeft className="w-4 h-4"/>Menu</Link>
      <h1 className="header-title text-4xl text-cocoa mb-6">Statistics</h1>

      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        <Stat label="Wins"        value={stats?.wins ?? 0} accent="terracotta"/>
        <Stat label="Losses"      value={stats?.losses ?? 0}/>
        <Stat label="Win rate"    value={`${stats?.winRate ?? 0}%`}/>
        <Stat label="Best streak" value={stats?.bestStreak ?? 0}/>
        <Stat label="Best time"   value={stats?.bestTimeSeconds ? formatSeconds(stats.bestTimeSeconds) : '—'}/>
        <Stat label="Avg time"    value={stats?.averageTimeSeconds ? formatSeconds(stats.averageTimeSeconds) : '—'}/>
        <Stat label="Tiles revealed" value={stats?.totalTilesRevealed ?? 0}/>
        <Stat label="Flags placed"   value={stats?.totalFlagsPlaced ?? 0}/>
      </div>

      {stats?.favoriteDifficulty && (
        <p className="text-warmgray text-sm mt-4">
          Favorite mode: <span className="font-semibold text-cocoa">{difficultyLabel(stats.favoriteDifficulty)}</span>
        </p>
      )}

      <h2 className="font-display font-bold text-2xl text-cocoa mt-8 mb-3 flex items-center gap-2">
        <Trophy className="w-5 h-5 text-terracotta"/>Achievements
      </h2>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        {(achievements?.catalog || []).map(a => {
          const got = (achievements?.unlocked || []).includes(a.id);
          return (
            <div key={a.id}
                 className={`glass-card p-4 flex items-center gap-3 ${got ? '' : 'opacity-55'}`}>
              <div className="text-3xl">{a.icon}</div>
              <div>
                <div className="font-display font-bold text-cocoa">{a.title}</div>
                <div className="text-sm text-warmgray">{a.description}</div>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

function Stat({ label, value, accent }) {
  return (
    <div className="glass-card p-4">
      <div className="text-xs uppercase tracking-wider text-warmgray font-semibold">{label}</div>
      <div className={`font-display font-black text-3xl mt-1 ${accent === 'terracotta' ? 'text-terracotta' : 'text-cocoa'}`}>
        {value}
      </div>
    </div>
  );
}
