import { useEffect } from 'react';
import { audio } from '../utils/audio';
import { storage } from '../utils/storage';

export default function useSound() {
  useEffect(() => {
    const s = storage.load();
    audio.setMuted(!!s.muted);
    audio.setVolume(typeof s.volume === 'number' ? s.volume : 0.5);
    const onAny = () => audio.resume();
    window.addEventListener('pointerdown', onAny, { once: true });
    return () => window.removeEventListener('pointerdown', onAny);
  }, []);
  return audio;
}
