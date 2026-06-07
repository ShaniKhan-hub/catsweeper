/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        cream:    '#f6efe2',
        parchment:'#efe5d2',
        sand:     '#e8dcc4',
        warmgray: '#9b8a76',
        cocoa:    '#5b4636',
        ember:    '#c97f5d',
        terracotta:'#b85a3a',
        moss:     '#7a8c6c',
        bluestone:'#a8b5bf',
        rose:     '#d9a39c',
        ink:      '#2b2218'
      },
      fontFamily: {
        display: ['"Fraunces"', 'serif'],
        body:    ['"Plus Jakarta Sans"', 'system-ui', 'sans-serif'],
        mono:    ['"JetBrains Mono"', 'monospace']
      },
      boxShadow: {
        'soft':    '0 6px 24px -8px rgba(91, 70, 54, 0.18), 0 2px 6px -2px rgba(91, 70, 54, 0.08)',
        'cozy':    '0 12px 40px -12px rgba(91, 70, 54, 0.28), 0 4px 12px -4px rgba(91, 70, 54, 0.10)',
        'inner-soft':'inset 0 2px 6px rgba(91, 70, 54, 0.10)',
        'glow-ember':'0 0 0 4px rgba(201, 127, 93, 0.22)'
      },
      animation: {
        'float-slow':    'float 6s ease-in-out infinite',
        'wiggle':        'wiggle 0.6s ease-in-out',
        'pop':           'pop 0.25s ease-out',
        'ripple':        'ripple 0.5s ease-out',
        'paw-drift':     'pawDrift 14s linear infinite',
        'breathe':       'breathe 4s ease-in-out infinite'
      },
      keyframes: {
        float:  { '0%,100%': { transform: 'translateY(0)' }, '50%': { transform: 'translateY(-8px)' } },
        wiggle: { '0%,100%':{transform:'rotate(0)'},'25%':{transform:'rotate(-3deg)'},'75%':{transform:'rotate(3deg)'} },
        pop:    { '0%':{transform:'scale(0.7)',opacity:0},'70%':{transform:'scale(1.08)',opacity:1},'100%':{transform:'scale(1)',opacity:1} },
        ripple: { '0%':{transform:'scale(0.85)',opacity:0.6},'100%':{transform:'scale(1.6)',opacity:0} },
        pawDrift:{ '0%':{transform:'translateY(0) rotate(0)'},'100%':{transform:'translateY(-120vh) rotate(20deg)'} },
        breathe: { '0%,100%':{transform:'scale(1)'},'50%':{transform:'scale(1.025)'} }
      },
      backgroundImage: {
        'paper-noise':"url(\"data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='240' height='240' viewBox='0 0 240 240'><filter id='n'><feTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='2' stitchTiles='stitch'/><feColorMatrix values='0 0 0 0 0.36  0 0 0 0 0.27  0 0 0 0 0.21  0 0 0 0.06 0'/></filter><rect width='100%' height='100%' filter='url(%23n)'/></svg>\")"
      }
    }
  },
  plugins: []
};
