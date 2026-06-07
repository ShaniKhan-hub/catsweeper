import React, { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { ArrowLeft, RotateCcw } from 'lucide-react';
import { useGame } from '../context/GameContext';
import Board from '../components/Board';
import HUD from '../components/HUD';
import Modal from '../components/Modal';
import Mascot from '../components/Mascot';
import ButtonPaw from '../components/ButtonPaw';
import { formatSeconds, difficultyLabel } from '../utils/format';

export default function GamePage() {
  const { game, sendMove, restart, profile, hasPending, loadPending, startGame } = useGame();
  const navigate = useNavigate();
  const [hintCell, setHintCell] = useState(null);

  // If no current game, try to load saved one or fall back to a new House Cat run
  useEffect(() => {
    (async () => {
      if (game) return;
      if (hasPending) {
        const g = await loadPending();
        if (g) return;
      }
      await startGame({ difficulty: 'HOUSE_CAT' });
    })();
  }, [game, hasPending, loadPending, startGame]);

  const onReveal = async (r, c) => { setHintCell(null); await sendMove('REVEAL', r, c); };
  const onFlag   = async (r, c) => { await sendMove('FLAG', r, c); };
  const onCatTreat = async () => { await sendMove('CAT_TREAT'); };
  const onHint = async () => {
    const next = await sendMove('HINT');
    if (next?.hintCell) setHintCell(next.hintCell);
  };
  const onPause = async () => {
    if (!game) return;
    await sendMove(game.status === 'PAUSED' ? 'RESUME' : 'PAUSE');
  };

  if (!game) {
    return (
      <div className="min-h-screen flex items-center justify-center text-warmgray">
        <div className="animate-pulse">Setting up the litter box…</div>
      </div>
    );
  }

  const ended = game.status === 'WON' || game.status === 'LOST';
  const paused = game.status === 'PAUSED';
  const mood = game.status === 'WON' ? 'happy'
            : game.status === 'LOST' ? 'hiss'
            : paused ? 'sleepy'
            : (game.flagsPlaced > 0 || game.score > 100) ? 'curious' : 'idle';

  return (
    <div className="relative z-10 min-h-screen px-3 sm:px-6 py-4 max-w-5xl mx-auto">
      <header className="flex items-center gap-2 mb-4">
        <Link to="/" className="pill"><ArrowLeft className="w-4 h-4"/>Menu</Link>
        <div className="ml-auto flex items-center gap-2">
          <button onClick={restart} className="pill hover:bg-cream"><RotateCcw className="w-4 h-4"/>Restart</button>
        </div>
      </header>

      <HUD game={game} onCatTreat={onCatTreat} onHint={onHint} onPause={onPause} />

      <div className="mt-4 flex items-center gap-3">
        <Mascot mood={mood} theme={profile?.activeTheme || 'ORANGE_CAT'} size={64} />
        <div className="text-cocoa">
          <div className="font-display text-lg leading-tight">{moodMessage(mood, game)}</div>
          <div className="text-xs text-warmgray">{difficultyLabel(game.difficulty)} · {game.rows}×{game.cols}</div>
        </div>
      </div>

      <main className="mt-4">
        <Board
          game={game}
          hintCell={hintCell}
          onReveal={onReveal}
          onFlag={onFlag}
        />
      </main>

      <p className="mt-3 text-xs text-warmgray text-center">
        Tap to reveal · Long-press to flag · Click a number to chord · Right-click also flags
      </p>

      <Modal
        open={paused}
        title="Paused"
        onClose={onPause}
        footer={<ButtonPaw variant="primary" onClick={onPause}>Resume</ButtonPaw>}
      >
        <p className="text-warmgray">The cat naps. Time is frozen until you tap resume.</p>
      </Modal>

      <Modal
        open={game.status === 'WON'}
        title="Purrfect victory!"
        footer={<>
          <ButtonPaw variant="secondary" onClick={() => navigate('/')}>Menu</ButtonPaw>
          <ButtonPaw variant="primary" onClick={restart}>Play again</ButtonPaw>
        </>}
      >
        <div className="flex items-center gap-4">
          <Mascot mood="happy" theme={profile?.activeTheme || 'ORANGE_CAT'} size={120} />
          <div>
            <div className="text-3xl font-display font-bold text-terracotta">{game.score} pts</div>
            <div className="text-warmgray">in {formatSeconds(game.elapsedSeconds)}</div>
            <div className="text-sm text-warmgray mt-1">{difficultyLabel(game.difficulty)}{game.daily ? ' · Daily' : ''}</div>
          </div>
        </div>
      </Modal>

      <Modal
        open={game.status === 'LOST'}
        title="Oh no, a cucumber!"
        footer={<>
          <ButtonPaw variant="secondary" onClick={() => navigate('/')}>Menu</ButtonPaw>
          <ButtonPaw variant="primary" onClick={restart}>Try again</ButtonPaw>
        </>}
      >
        <div className="flex items-center gap-4">
          <Mascot mood="scared" theme={profile?.activeTheme || 'ORANGE_CAT'} size={120} />
          <div className="text-warmgray">
            You revealed <span className="font-bold text-cocoa">{Math.round((game.tiles.filter(t => t.revealed && t.type !== 'TRAP').length))} </span>
            safe tiles before being startled. Better luck next prowl!
          </div>
        </div>
      </Modal>
    </div>
  );
}

function moodMessage(mood, game) {
  if (mood === 'happy')   return 'You are doing pawsitively wonderful.';
  if (mood === 'hiss')    return 'Hiss! Watch out for that one.';
  if (mood === 'sleepy')  return 'Zzz… resume when you are ready.';
  if (mood === 'curious') return 'Hmm, this one looks suspicious.';
  return 'A quiet afternoon by the window.';
}
