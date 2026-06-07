import React, { useMemo } from 'react';
import Tile from './Tile';

export default function Board({ game, hintCell, onReveal, onFlag }) {
  const ended = game.status === 'WON' || game.status === 'LOST';

  // Build a 2D map for fast lookups
  const grid = useMemo(() => {
    const g = Array.from({ length: game.rows }, () => Array(game.cols).fill(null));
    for (const t of game.tiles) g[t.r][t.c] = t;
    return g;
  }, [game.tiles, game.rows, game.cols]);

  return (
    <div className="w-full overflow-auto">
      <div
        className="mx-auto p-2 sm:p-3 rounded-2xl bg-cocoa/5 border border-cocoa/10 shadow-inner-soft"
        style={{
          display: 'grid',
          gridTemplateColumns: `repeat(${game.cols}, minmax(0, 1fr))`,
          gap: 'clamp(2px, 0.6vw, 4px)',
          width: '100%',
          maxWidth: `min(96vw, ${game.cols * 48 + 24}px)`
        }}
      >
        {grid.flatMap((row, r) => row.map((tile, c) => (
          <Tile
            key={`${r}-${c}`}
            tile={tile}
            ended={ended}
            hint={hintCell && hintCell[0] === r && hintCell[1] === c}
            onReveal={onReveal}
            onFlag={onFlag}
          />
        )))}
      </div>
    </div>
  );
}
