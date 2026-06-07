import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Play, Settings as Cog, BarChart3, Palette, Zap, ArrowRight } from 'lucide-react';
import { useGame } from '../context/GameContext';
import Mascot from '../components/Mascot';
import ButtonPaw from '../components/ButtonPaw';
import Modal from '../components/Modal';
import { difficultyLabel } from '../utils/format';

const DIFFS = ['KITTEN', 'HOUSE_CAT', 'TIGER', 'CHAOS_CAT'];

export default function MainMenu() {
  const { profile, hasPending, loadPending, startGame, loading } = useGame();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [diff, setDiff] = useState('HOUSE_CAT');
  const [nineLives, setNineLives] = useState(false);
  const [luckyPaw, setLuckyPaw] = useState(false);
  const [daily, setDaily] = useState(false);

  const handlePlay = async () => {
    await startGame({ difficulty: diff, nineLives, luckyPaw, dailyChallenge: daily });
    setOpen(false);
    navigate('/play');
  };

  const handleContinue = async () => {
    const g = await loadPending();
    if (g) navigate('/play');
  };

  return (
    <div className="relative z-10 min-h-screen flex flex-col items-center justify-center px-4 py-10">
      <motion.div
        initial={{ y: 30, opacity: 0 }} animate={{ y: 0, opacity: 1 }}
        transition={{ duration: 0.7, ease: 'easeOut' }}
        className="text-center max-w-2xl"
      >
        <div className="flex justify-center mb-2 animate-float-slow">
          <Mascot mood="happy" theme={profile?.activeTheme || 'ORANGE_CAT'} size={140} />
        </div>
        <h1 className="header-title text-6xl sm:text-7xl md:text-8xl text-cocoa leading-[0.9]">
          Cat<span className="text-terracotta italic font-serif">sweeper</span>
        </h1>
        <p className="mt-3 text-warmgray text-lg sm:text-xl max-w-md mx-auto">
          A cozy little game of <em>paws</em> and <em>caution</em>.
          Reveal the floor, dodge the dogs, and don't step on a cucumber.
        </p>
      </motion.div>

      <motion.div
        initial="hidden" animate="show"
        variants={{ hidden: {}, show: { transition: { staggerChildren: 0.06, delayChildren: 0.4 } } }}
        className="mt-10 grid grid-cols-1 sm:grid-cols-2 gap-3 w-full max-w-md"
      >
        <motion.div variants={fade}>
          <ButtonPaw variant="primary" onClick={() => setOpen(true)} className="w-full text-lg py-4">
            <Play className="w-5 h-5"/> Play
          </ButtonPaw>
        </motion.div>
        <motion.div variants={fade}>
          <ButtonPaw
            variant="ember"
            onClick={handleContinue}
            disabled={!hasPending}
            className={`w-full text-lg py-4 ${!hasPending ? 'opacity-50 pointer-events-none' : ''}`}
          >
            <ArrowRight className="w-5 h-5"/> Continue
          </ButtonPaw>
        </motion.div>
        <motion.div variants={fade}>
          <Link to="/stats"><ButtonPaw variant="secondary" className="w-full"><BarChart3 className="w-5 h-5"/>Statistics</ButtonPaw></Link>
        </motion.div>
        <motion.div variants={fade}>
          <Link to="/themes"><ButtonPaw variant="secondary" className="w-full"><Palette className="w-5 h-5"/>Themes</ButtonPaw></Link>
        </motion.div>
        <motion.div variants={fade} className="sm:col-span-2">
          <Link to="/settings"><ButtonPaw variant="secondary" className="w-full"><Cog className="w-5 h-5"/>Settings</ButtonPaw></Link>
        </motion.div>
      </motion.div>

      <p className="mt-10 text-xs text-warmgray/80 max-w-md text-center">
        Built as an OOP semester project · Java Spring Boot backend · React + Tailwind frontend
      </p>

      <Modal
        open={open} onClose={() => setOpen(false)}
        title="Pick your prowl"
        footer={<>
          <ButtonPaw variant="secondary" onClick={() => setOpen(false)}>Cancel</ButtonPaw>
          <ButtonPaw variant="primary" onClick={handlePlay}>
            {loading ? 'Setting up...' : <><Zap className="w-4 h-4"/>Start</>}
          </ButtonPaw>
        </>}
      >
        <div className="space-y-4">
          <div>
            <div className="text-sm text-warmgray mb-2 font-semibold uppercase tracking-wider">Difficulty</div>
            <div className="grid grid-cols-2 gap-2">
              {DIFFS.map((d) => (
                <button
                  key={d}
                  onClick={() => setDiff(d)}
                  className={`rounded-2xl py-3 px-3 border text-sm font-semibold transition-all
                    ${diff === d ? 'bg-cocoa text-cream border-cocoa shadow-cozy'
                                 : 'bg-white/70 text-cocoa border-cocoa/10 hover:bg-cream'}`}
                >
                  {difficultyLabel(d)}
                </button>
              ))}
            </div>
          </div>
          <Toggle label="Nine Lives Mode" hint="Survive up to 3 mistakes" value={nineLives} onChange={setNineLives}/>
          <Toggle label="Lucky Paw" hint="25% chance to dodge a trap" value={luckyPaw} onChange={setLuckyPaw}/>
          <Toggle label="Daily Cat Challenge" hint="Same seeded board for everyone today" value={daily} onChange={setDaily}/>
        </div>
      </Modal>
    </div>
  );
}

const fade = { hidden: { y: 14, opacity: 0 }, show: { y: 0, opacity: 1, transition: { duration: 0.45 } } };

function Toggle({ label, hint, value, onChange }) {
  return (
    <button
      type="button"
      onClick={() => onChange(!value)}
      className="w-full flex items-center gap-3 rounded-2xl border border-cocoa/10 bg-white/70 p-3 hover:bg-cream"
    >
      <div className={`w-11 h-7 rounded-full p-0.5 transition-colors
        ${value ? 'bg-terracotta' : 'bg-cocoa/15'}`}>
        <div className={`w-6 h-6 bg-cream rounded-full shadow-soft transition-transform
          ${value ? 'translate-x-4' : 'translate-x-0'}`}/>
      </div>
      <div className="text-left">
        <div className="font-semibold text-cocoa text-sm">{label}</div>
        {hint && <div className="text-xs text-warmgray">{hint}</div>}
      </div>
    </button>
  );
}
