import React from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { useGame } from '../context/GameContext';

export default function AchievementToast() {
  const { toasts } = useGame();
  return (
    <div className="fixed top-4 right-4 z-[60] flex flex-col gap-2 max-w-[92vw]">
      <AnimatePresence>
        {toasts.map(t => (
          <motion.div
            key={t.id}
            layout
            initial={{ opacity: 0, x: 60, scale: 0.95 }}
            animate={{ opacity: 1, x: 0, scale: 1 }}
            exit={{ opacity: 0, x: 60 }}
            transition={{ type: 'spring', stiffness: 300, damping: 26 }}
            className="glass-card px-4 py-3 flex items-center gap-3 min-w-[260px]"
          >
            <div className="text-2xl">{t.icon || (t.kind === 'theme' ? '🎨' : '🏆')}</div>
            <div className="flex-1">
              <div className="text-xs uppercase tracking-wider text-warmgray font-semibold">
                {t.kind === 'theme' ? 'Theme' : 'Achievement'}
              </div>
              <div className="font-display font-bold text-cocoa leading-tight">{t.title}</div>
              {t.body && <div className="text-sm text-warmgray">{t.body}</div>}
            </div>
          </motion.div>
        ))}
      </AnimatePresence>
    </div>
  );
}
