import React from 'react';
import { motion } from 'framer-motion';
import { themeAccent } from '../utils/format';

/**
 * Animated SVG cat mascot. Mood is one of:
 *   idle | happy | scared | sleepy | curious | hiss
 * The mascot's body color follows the active theme accent.
 */
export default function Mascot({ mood = 'idle', theme = 'ORANGE_CAT', size = 128 }) {
  const accent = themeAccent(theme);
  const dark = theme === 'BLACK_CAT';
  const bodyShade = darken(accent, 14);
  const eyeShape = mood === 'sleepy' ? 'closed' :
                   mood === 'scared' ? 'wide'   :
                   mood === 'hiss'   ? 'angry'  :
                   mood === 'happy'  ? 'happy'  :
                   mood === 'curious'? 'curious': 'open';
  const blushColor = mood === 'happy' ? '#e8a89a' : 'transparent';

  // Body + head wrapper animation
  const wrapperVariants = {
    idle:    { y: [0, -3, 0], transition: { duration: 4, repeat: Infinity, ease: 'easeInOut' } },
    happy:   { y: [0, -8, 0], rotate: [0, -2, 2, 0], transition: { duration: 1.2, repeat: Infinity } },
    scared:  { x: [0, -3, 3, -2, 2, 0], transition: { duration: 0.45, repeat: Infinity } },
    sleepy:  { y: [0, -1.5, 0], transition: { duration: 5, repeat: Infinity, ease: 'easeInOut' } },
    curious: { rotate: [-3, 3, -3], transition: { duration: 2.4, repeat: Infinity, ease: 'easeInOut' } },
    hiss:    { scale: [1, 1.06, 1], transition: { duration: 0.35, repeat: Infinity } }
  };

  return (
    <motion.div
      className="inline-block select-none"
      style={{ width: size, height: size, color: dark ? '#e8dcc4' : '#2b2218' }}
      variants={wrapperVariants}
      animate={mood}
      aria-hidden
    >
      <svg viewBox="0 0 200 200" width="100%" height="100%">
        {/* shadow */}
        <ellipse cx="100" cy="178" rx="58" ry="7" fill="#000" opacity="0.10" />

        {/* body */}
        <motion.ellipse
          cx="100" cy="138" rx="58" ry="40"
          fill={accent}
          animate={{ scaleY: mood === 'sleepy' ? [1, 1.02, 1] : 1 }}
          transition={{ duration: 4, repeat: Infinity }}
        />

        {/* tail */}
        <motion.path
          d="M 152 142 Q 180 130 170 90"
          fill="none" stroke={accent} strokeWidth="14" strokeLinecap="round"
          animate={{ d: mood === 'happy'
            ? ['M 152 142 Q 180 130 170 90','M 152 142 Q 178 110 156 80','M 152 142 Q 180 130 170 90']
            : 'M 152 142 Q 180 130 170 90' }}
          transition={{ duration: 1.0, repeat: Infinity }}
        />

        {/* head */}
        <g>
          {/* ears */}
          <polygon points="58,68 50,30 82,58"  fill={accent} />
          <polygon points="142,68 150,30 118,58" fill={accent} />
          <polygon points="62,62 60,42 76,58"  fill={blend(accent, '#ffd5b8', 0.5)} />
          <polygon points="138,62 140,42 124,58" fill={blend(accent, '#ffd5b8', 0.5)} />

          {/* face */}
          <ellipse cx="100" cy="92" rx="48" ry="44" fill={accent} />

          {/* cheeks */}
          <circle cx="76" cy="106" r="6" fill={blushColor} />
          <circle cx="124" cy="106" r="6" fill={blushColor} />

          {/* eyes */}
          <Eyes shape={eyeShape} dark={dark} />

          {/* nose */}
          <path d="M 96 102 L 104 102 L 100 108 Z" fill={dark ? '#e8a89a' : '#b85a3a'} />
          {/* mouth */}
          <Mouth mood={mood} />

          {/* whiskers */}
          <g stroke={dark ? '#e8dcc4' : '#5b4636'} strokeWidth="1.5" strokeLinecap="round" opacity="0.7">
            <line x1="62" y1="108" x2="42" y2="104" />
            <line x1="62" y1="114" x2="42" y2="118" />
            <line x1="138" y1="108" x2="158" y2="104" />
            <line x1="138" y1="114" x2="158" y2="118" />
          </g>
        </g>

        {/* sleep Zs */}
        {mood === 'sleepy' && (
          <g fill={dark ? '#e8dcc4' : '#5b4636'} fontFamily="Fraunces, serif" fontWeight="700">
            <motion.text x="150" y="60" fontSize="14"
              animate={{ y: [60, 40], opacity: [0, 1, 0] }}
              transition={{ duration: 3, repeat: Infinity, ease: 'easeOut' }}>z</motion.text>
            <motion.text x="160" y="46" fontSize="20"
              animate={{ y: [46, 18], opacity: [0, 1, 0] }}
              transition={{ duration: 3, repeat: Infinity, delay: 1.0, ease: 'easeOut' }}>Z</motion.text>
          </g>
        )}
        {/* hiss spikes */}
        {mood === 'hiss' && (
          <g stroke={accent} strokeWidth="3" strokeLinecap="round">
            <line x1="50" y1="48" x2="40" y2="38"/>
            <line x1="100" y1="36" x2="100" y2="22"/>
            <line x1="150" y1="48" x2="160" y2="38"/>
          </g>
        )}
      </svg>

      {/* purr indicator */}
      {mood === 'happy' && (
        <motion.div
          className="absolute"
          style={{ display: 'inline-block' }}
          initial={{ opacity: 0 }} animate={{ opacity: [0, 1, 0] }}
          transition={{ duration: 2, repeat: Infinity }}
        />
      )}
    </motion.div>
  );
}

function Eyes({ shape, dark }) {
  const fill = dark ? '#1a1611' : '#2b2218';
  if (shape === 'closed') {
    return (
      <g stroke={fill} strokeWidth="3" strokeLinecap="round" fill="none">
        <path d="M 76 96 Q 82 92 88 96" />
        <path d="M 112 96 Q 118 92 124 96" />
      </g>
    );
  }
  if (shape === 'happy') {
    return (
      <g stroke={fill} strokeWidth="3" strokeLinecap="round" fill="none">
        <path d="M 74 100 Q 82 92 90 100" />
        <path d="M 110 100 Q 118 92 126 100" />
      </g>
    );
  }
  if (shape === 'wide') {
    return (
      <g fill={fill}>
        <ellipse cx="82" cy="96" rx="9" ry="11" fill="white" stroke={fill} strokeWidth="2" />
        <ellipse cx="118" cy="96" rx="9" ry="11" fill="white" stroke={fill} strokeWidth="2" />
        <circle cx="82" cy="98" r="4" />
        <circle cx="118" cy="98" r="4" />
      </g>
    );
  }
  if (shape === 'angry') {
    return (
      <g fill={fill}>
        <path d="M 70 90 L 92 96 L 70 102 Z" />
        <path d="M 130 90 L 108 96 L 130 102 Z" />
      </g>
    );
  }
  if (shape === 'curious') {
    return (
      <g fill={fill}>
        <ellipse cx="82" cy="96" rx="6" ry="8" />
        <ellipse cx="120" cy="98" rx="6" ry="8" />
        <circle cx="84" cy="93" r="1.6" fill="white" />
        <circle cx="122" cy="95" r="1.6" fill="white" />
      </g>
    );
  }
  // open / idle
  return (
    <g fill={fill}>
      <ellipse cx="82" cy="98" rx="6" ry="8" />
      <ellipse cx="118" cy="98" rx="6" ry="8" />
      <circle cx="83" cy="95" r="1.6" fill="white" />
      <circle cx="119" cy="95" r="1.6" fill="white" />
    </g>
  );
}

function Mouth({ mood }) {
  const stroke = '#2b2218';
  if (mood === 'happy') {
    return <path d="M 92 116 Q 100 126 108 116" fill="none" stroke={stroke} strokeWidth="2.5" strokeLinecap="round"/>;
  }
  if (mood === 'scared' || mood === 'hiss') {
    return <ellipse cx="100" cy="118" rx="5" ry="7" fill="#2b2218"/>;
  }
  if (mood === 'sleepy') {
    return <path d="M 96 116 Q 100 118 104 116" fill="none" stroke={stroke} strokeWidth="2" strokeLinecap="round"/>;
  }
  return (
    <g fill="none" stroke={stroke} strokeWidth="2.2" strokeLinecap="round">
      <path d="M 92 114 Q 100 120 100 114" />
      <path d="M 100 114 Q 100 120 108 114" />
    </g>
  );
}

/* ---------- color helpers ---------- */
function hex2rgb(h) { const x = h.replace('#', ''); return [0,2,4].map(i=>parseInt(x.slice(i,i+2),16)); }
function rgb2hex(r,g,b){return '#'+[r,g,b].map(v=>Math.max(0,Math.min(255,v|0)).toString(16).padStart(2,'0')).join('');}
function darken(h, pct){ const [r,g,b] = hex2rgb(h); const k = 1 - pct/100; return rgb2hex(r*k,g*k,b*k); }
function blend(a,b,t){ const A=hex2rgb(a),B=hex2rgb(b); return rgb2hex(A[0]+(B[0]-A[0])*t, A[1]+(B[1]-A[1])*t, A[2]+(B[2]-A[2])*t); }
