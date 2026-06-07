export function formatSeconds(total) {
  if (!total || total < 0) return '00:00';
  const m = Math.floor(total / 60).toString().padStart(2, '0');
  const s = Math.floor(total % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
}

export function difficultyLabel(d) {
  return ({
    KITTEN: 'Kitten',
    HOUSE_CAT: 'House Cat',
    TIGER: 'Tiger',
    CHAOS_CAT: 'Chaos Cat'
  })[d] || d;
}

export function trapEmoji(kind) {
  return ({
    DOG: '🐶', VACUUM: '🧹', CUCUMBER: '🥒',
    WATER: '💧', ALARM: '⏰', CARRIER: '🧺'
  })[kind] || '✦';
}

export function themeAccent(theme) {
  return ({
    ORANGE_CAT: '#e08c5b',
    BLACK_CAT: '#3b3742',
    WHITE_CAT: '#d6c8b1',
    CALICO: '#c97f5d',
    SIAMESE: '#b88a6a',
    ROYAL_PERSIAN: '#9b6b9e'
  })[theme] || '#e08c5b';
}
