import React, { memo } from 'react';
import { motion } from 'framer-motion';
import useLongPress from '../hooks/useLongPress';
import { trapEmoji } from '../utils/format';

/**
 * Single cell. Visual states:
 *   hidden  — soft cream button with subtle shadow
 *   flagged — paw icon
 *   revealed empty — sunken parchment
 *   revealed number — sunken parchment + colored digit
 *   revealed trap — red wash + danger emoji
 */
const Tile = memo(function Tile({ tile, onReveal, onFlag, ended, hint }) {
  const isHidden = !tile.revealed;
  const isFlag = !!tile.flagged;
  const isTrap = tile.type === 'TRAP' && tile.revealed;
  const isNumber = tile.type === 'NUMBER' && tile.revealed;
  const isEmpty = tile.type === 'EMPTY' && tile.revealed;

  const longPress = useLongPress({
    onLongPress: () => { if (isHidden && !ended) onFlag(tile.r, tile.c); },
    onClick: () => {
      if (ended) return;
      if (isFlag) { onFlag(tile.r, tile.c); return; }
      if (isHidden) onReveal(tile.r, tile.c);
      else if (isNumber) onReveal(tile.r, tile.c); // chord on number click
    },
    onContextMenu: () => { if (!ended && isHidden) onFlag(tile.r, tile.c); }
  });

  let inner = null;
  if (isFlag && !tile.revealed) {
    inner = <span className="text-base sm:text-lg">🐾</span>;
  } else if (isTrap) {
    inner = <span className="text-base sm:text-lg">{trapEmoji(tile.trapKind)}</span>;
  } else if (isNumber) {
    inner = <span className={`font-mono font-bold num-${tile.n}`}>{tile.n}</span>;
  }

  const baseClass = isHidden
    ? 'bg-gradient-to-b from-[#f3e8d4] to-[#e6d6ba] hover:from-[#f8eedb] hover:to-[#ecdcc0] active:from-[#e8d8bc] active:to-[#dac6a3] shadow-soft border border-[#d8c4a4]'
    : isTrap
      ? 'bg-gradient-to-b from-[#e8b4a3] to-[#d28a78] border border-[#b85a3a] shadow-inner-soft'
      : 'bg-[#f0e5cf] border border-[#dac6a3] shadow-inner-soft';

  return (
    <motion.button
      type="button"
      layout={false}
      initial={false}
      animate={tile.revealed ? { scale: [0.7, 1.05, 1] } : { scale: 1 }}
      transition={{ duration: 0.25 }}
      className={`relative aspect-square w-full rounded-md sm:rounded-lg
                  flex items-center justify-center
                  text-cocoa font-semibold no-select
                  outline-none focus:outline-none
                  ${baseClass}
                  ${hint ? 'ring-2 ring-ember animate-pulse' : ''}`}
      style={{ minWidth: 0 }}
      {...longPress}
    >
      {inner}
    </motion.button>
  );
});

export default Tile;
