const KEY = 'catsweeper.v1';

export const storage = {
  load() {
    try {
      const raw = localStorage.getItem(KEY);
      return raw ? JSON.parse(raw) : {};
    } catch { return {}; }
  },
  save(patch) {
    const cur = storage.load();
    const next = { ...cur, ...patch };
    try { localStorage.setItem(KEY, JSON.stringify(next)); } catch {}
    return next;
  },
  reset() { try { localStorage.removeItem(KEY); } catch {} }
};

export function ensurePlayerId() {
  const s = storage.load();
  if (s.playerId) return s.playerId;
  const id = 'p_' + Math.random().toString(36).slice(2, 10) +
                  Date.now().toString(36).slice(-4);
  storage.save({ playerId: id });
  return id;
}
