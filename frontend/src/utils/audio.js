// Tiny WebAudio synthesizer so the project ships with zero audio files.
// Each effect is a short tone or noise burst shaped with an envelope.

let ctx = null;
let masterGain = null;
let muted = false;
let volume = 0.5;

function ensure() {
  if (ctx) return ctx;
  try {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    if (!Ctx) return null;
    ctx = new Ctx();
    masterGain = ctx.createGain();
    masterGain.gain.value = volume;
    masterGain.connect(ctx.destination);
  } catch { ctx = null; }
  return ctx;
}

function tone({ freq = 440, type = 'sine', dur = 0.12, gain = 0.25,
                attack = 0.005, release = 0.08, slideTo = null } = {}) {
  if (muted) return;
  const c = ensure(); if (!c) return;
  const o = c.createOscillator();
  const g = c.createGain();
  o.type = type;
  const t = c.currentTime;
  o.frequency.setValueAtTime(freq, t);
  if (slideTo) o.frequency.exponentialRampToValueAtTime(slideTo, t + dur);
  g.gain.setValueAtTime(0, t);
  g.gain.linearRampToValueAtTime(gain, t + attack);
  g.gain.exponentialRampToValueAtTime(0.0001, t + dur + release);
  o.connect(g); g.connect(masterGain);
  o.start(t); o.stop(t + dur + release + 0.02);
}

function noise({ dur = 0.12, gain = 0.18, filterFreq = 1200 } = {}) {
  if (muted) return;
  const c = ensure(); if (!c) return;
  const buf = c.createBuffer(1, c.sampleRate * dur, c.sampleRate);
  const data = buf.getChannelData(0);
  for (let i = 0; i < data.length; i++) data[i] = (Math.random() * 2 - 1) * 0.6;
  const src = c.createBufferSource();
  src.buffer = buf;
  const filt = c.createBiquadFilter();
  filt.type = 'lowpass'; filt.frequency.value = filterFreq;
  const g = c.createGain();
  const t = c.currentTime;
  g.gain.setValueAtTime(gain, t);
  g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
  src.connect(filt); filt.connect(g); g.connect(masterGain);
  src.start(t); src.stop(t + dur + 0.02);
}

export const audio = {
  setMuted(v) { muted = !!v; },
  isMuted() { return muted; },
  setVolume(v) {
    volume = Math.max(0, Math.min(1, v));
    if (masterGain) masterGain.gain.value = volume;
  },
  resume() { const c = ensure(); if (c && c.state === 'suspended') c.resume(); },

  click()    { tone({ freq: 540, type: 'triangle', dur: 0.04, gain: 0.18 }); },
  reveal()   { tone({ freq: 380, type: 'sine', dur: 0.07, slideTo: 620, gain: 0.20 }); },
  flag()     { tone({ freq: 660, type: 'square', dur: 0.05, gain: 0.12 }); },
  hover()    { tone({ freq: 880, type: 'sine', dur: 0.025, gain: 0.06 }); },
  meow() {
    tone({ freq: 520, type: 'triangle', dur: 0.18, slideTo: 360, gain: 0.22, release: 0.18 });
    setTimeout(() => tone({ freq: 460, type: 'triangle', dur: 0.16, slideTo: 600, gain: 0.18, release: 0.18 }), 110);
  },
  win() {
    [523, 659, 784, 1046].forEach((f, i) => setTimeout(() => tone({
      freq: f, type: 'triangle', dur: 0.14, gain: 0.22, release: 0.18
    }), i * 90));
  },
  lose() {
    tone({ freq: 220, type: 'sawtooth', dur: 0.18, slideTo: 90, gain: 0.22, release: 0.25 });
    setTimeout(() => noise({ dur: 0.25, gain: 0.10, filterFreq: 700 }), 90);
  },
  combo()    { tone({ freq: 740, type: 'triangle', dur: 0.10, slideTo: 1100, gain: 0.18 }); }
};
