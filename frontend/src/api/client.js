// Thin fetch wrapper. Vite proxies /api → http://localhost:8080 in dev.

const API = '/api';

async function request(path, opts = {}) {
  const res = await fetch(API + path, {
    headers: { 'Content-Type': 'application/json' },
    ...opts
  });
  if (!res.ok) throw new Error(`HTTP ${res.status} on ${path}`);
  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  // Profile
  createProfile: (id, name) => request('/profiles', {
    method: 'POST', body: JSON.stringify({ id, name })
  }),
  getProfile: (id) => request(`/profiles/${id}`),
  renameProfile: (id, name) => request(`/profiles/${id}/name`, {
    method: 'PUT', body: JSON.stringify({ name })
  }),
  setActiveTheme: (id, theme) => request(`/profiles/${id}/theme`, {
    method: 'PUT', body: JSON.stringify({ theme })
  }),

  // Stats
  stats: (playerId) => request(`/players/${playerId}/stats`),
  achievements: (playerId) => request(`/players/${playerId}/achievements`),
  themes: (playerId) => request(`/players/${playerId}/themes`),

  // Game
  newGame: (payload) => request('/games', {
    method: 'POST', body: JSON.stringify(payload)
  }),
  getGame: (id) => request(`/games/${id}`),
  move: (id, action, row = 0, col = 0) => request(`/games/${id}/move`, {
    method: 'POST', body: JSON.stringify({ action, row, col })
  }),
  restart: (id) => request(`/games/${id}/restart`, { method: 'POST' })
};
