import React, { useEffect, useState } from 'react';
import { motion } from 'framer-motion';
import { Clock, Flag, Heart, Sparkles, Cookie } from 'lucide-react';
import { formatSeconds, difficultyLabel } from '../utils/format';

export default function HUD({ game, onCatTreat, onHint, onPause }) {
  const [tick, setTick] = useState(0);
  const ended = game.status === 'WON' || game.status === 'LOST';

  // Local 1Hz tick so the timer feels live without spamming the API
  useEffect(() => {
    if (ended || game.status === 'PAUSED') return;
    const id = setInterval(() => setTick((n) => n + 1), 1000);
    return () => clearInterval(id);
  }, [ended, game.status, game.id]);

  const elapsed = ended ? game.elapsedSeconds : (game.elapsedSeconds + tick);
  const trapsLeft = Math.max(0, game.trapCount - game.flagsPlaced);

  return (
    <div className="glass-card p-3 sm:p-4 flex flex-wrap items-center gap-2 sm:gap-3">
      <div className="flex items-center gap-2 flex-1 min-w-[140px]">
        <span className="pill"><Clock className="w-4 h-4"/>{formatSeconds(elapsed)}</span>
        <span className="pill"><Flag className="w-4 h-4 text-terracotta"/>{trapsLeft}</span>
      </div>

      <div className="flex items-center gap-2">
        <motion.span
          key={game.score}
          initial={{ scale: 1.2, color: '#b85a3a' }}
          animate={{ scale: 1, color: '#5b4636' }}
          transition={{ duration: 0.3 }}
          className="pill font-mono font-bold"
        >
          <Sparkles className="w-4 h-4"/>{game.score}
        </motion.span>
        {game.nineLives && (
          <span className="pill">
            <Heart className="w-4 h-4 text-terracotta"/>
            <span className="font-mono">{game.livesRemaining}</span>
          </span>
        )}
      </div>

      <div className="hidden sm:block text-warmgray text-sm font-semibold pr-1">
        {difficultyLabel(game.difficulty)}{game.daily ? ' · Daily' : ''}
      </div>

      <div className="flex items-center gap-2 ml-auto">
        <button
          onClick={onCatTreat}
          disabled={ended || game.catTreatsUsed >= 3}
          className="pill hover:bg-cream disabled:opacity-50"
          title="Cat Treat: reveal a safe tile"
        >
          <Cookie className="w-4 h-4 text-ember"/>
          <span className="font-mono">{3 - game.catTreatsUsed}</span>
        </button>
        <button
          onClick={onHint}
          disabled={ended}
          className="pill hover:bg-cream disabled:opacity-50"
          title="Hint (-25 score)"
        >💡</button>
        <button
          onClick={onPause}
          disabled={ended}
          className="pill hover:bg-cream disabled:opacity-50"
          title={game.status === 'PAUSED' ? 'Resume' : 'Pause'}
        >{game.status === 'PAUSED' ? '▶' : '⏸'}</button>
      </div>
    </div>
  );
}
