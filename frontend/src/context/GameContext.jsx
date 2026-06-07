import React, { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api } from '../api/client';
import { ensurePlayerId, storage } from '../utils/storage';
import { audio } from '../utils/audio';

const Ctx = createContext(null);
export const useGame = () => useContext(Ctx);

export function GameProvider({ children }) {
  const [playerId] = useState(() => ensurePlayerId());
  const [profile, setProfile] = useState(null);
  const [stats, setStats] = useState(null);
  const [themes, setThemes] = useState(null);
  const [achievements, setAchievements] = useState(null);

  const [game, setGame] = useState(null);
  const [pendingId, setPendingId] = useState(() => storage.load().lastGameId || null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const [settings, setSettings] = useState(() => {
    const s = storage.load();
    return {
      muted: !!s.muted,
      volume: typeof s.volume === 'number' ? s.volume : 0.5,
      reduceMotion: !!s.reduceMotion,
      hapticEnabled: s.hapticEnabled !== false
    };
  });

  const [toasts, setToasts] = useState([]);
  const toastIdRef = useRef(0);

  // Sync audio when settings change
  useEffect(() => {
    audio.setMuted(settings.muted);
    audio.setVolume(settings.volume);
    storage.save({
      muted: settings.muted,
      volume: settings.volume,
      reduceMotion: settings.reduceMotion,
      hapticEnabled: settings.hapticEnabled
    });
  }, [settings]);

  const refreshProfile = useCallback(async () => {
    try {
      const p = await api.getProfile(playerId);
      setProfile(p);
    } catch (e) { setError(e.message); }
  }, [playerId]);

  const refreshStats = useCallback(async () => {
    try { setStats(await api.stats(playerId)); }
    catch (e) { setError(e.message); }
  }, [playerId]);

  const refreshThemes = useCallback(async () => {
    try { setThemes(await api.themes(playerId)); }
    catch (e) { setError(e.message); }
  }, [playerId]);

  const refreshAchievements = useCallback(async () => {
    try { setAchievements(await api.achievements(playerId)); }
    catch (e) { setError(e.message); }
  }, [playerId]);

  // Bootstrap profile on first mount
  useEffect(() => {
    (async () => {
      try {
        await api.createProfile(playerId, storage.load().name || null);
        await Promise.all([refreshProfile(), refreshStats(), refreshThemes(), refreshAchievements()]);
      } catch (e) { setError(e.message); }
    })();
  }, [playerId, refreshProfile, refreshStats, refreshThemes, refreshAchievements]);

  const pushToast = useCallback((toast) => {
    const id = ++toastIdRef.current;
    setToasts((cur) => [...cur, { id, ...toast }]);
    setTimeout(() => setToasts((cur) => cur.filter(t => t.id !== id)), toast.duration || 3500);
  }, []);

  const startGame = useCallback(async ({
    difficulty = 'HOUSE_CAT', nineLives = false, luckyPaw = false, dailyChallenge = false
  } = {}) => {
    setLoading(true); setError(null);
    try {
      const g = await api.newGame({ playerId, difficulty, nineLives, luckyPaw, dailyChallenge });
      setGame(g);
      setPendingId(g.id);
      storage.save({ lastGameId: g.id });
      audio.click();
      return g;
    } catch (e) { setError(e.message); throw e; }
    finally { setLoading(false); }
  }, [playerId]);

  const loadPending = useCallback(async () => {
    if (!pendingId) return null;
    try {
      const g = await api.getGame(pendingId);
      setGame(g);
      return g;
    } catch {
      setPendingId(null);
      storage.save({ lastGameId: null });
      return null;
    }
  }, [pendingId]);

  // Helper to detect newly-unlocked things vs. previous profile state
  const prevUnlocksRef = useRef({ achievements: new Set(), themes: new Set() });
  const detectUnlocks = useCallback(async () => {
    const [ach, th] = await Promise.all([api.achievements(playerId), api.themes(playerId)]);
    setAchievements(ach); setThemes(th);
    const prevA = prevUnlocksRef.current.achievements;
    const prevT = prevUnlocksRef.current.themes;
    const curA = new Set(ach?.unlocked || []);
    const curT = new Set(th?.unlocked || []);
    const newA = [...curA].filter(x => !prevA.has(x));
    const newT = [...curT].filter(x => !prevT.has(x));
    prevUnlocksRef.current = { achievements: curA, themes: curT };
    if (prevA.size > 0) { // skip first-load noise
      newA.forEach(id => {
        const def = (ach?.catalog || []).find(a => a.id === id);
        if (def) pushToast({ kind: 'achievement', title: def.title, body: def.description, icon: def.icon });
      });
      newT.forEach(id => pushToast({ kind: 'theme', title: 'New theme unlocked', body: id.replace(/_/g, ' ') }));
    }
  }, [playerId, pushToast]);

  const sendMove = useCallback(async (action, row = 0, col = 0) => {
    if (!game) return;
    const prevStatus = game.status;
    try {
      const next = await api.move(game.id, action, row, col);
      setGame(next);
      if (action === 'REVEAL' || action === 'CHORD') audio.reveal();
      if (action === 'FLAG') audio.flag();
      if (action === 'CAT_TREAT') audio.combo();
      if (next.status === 'WON' && prevStatus !== 'WON') {
        audio.win();
        await Promise.all([refreshStats(), detectUnlocks(), refreshProfile()]);
      } else if (next.status === 'LOST' && prevStatus !== 'LOST') {
        audio.lose();
        await refreshStats();
      }
      return next;
    } catch (e) { setError(e.message); }
  }, [game, refreshStats, refreshProfile, detectUnlocks]);

  const restart = useCallback(async () => {
    if (!game) return;
    try {
      const g = await api.restart(game.id);
      setGame(g);
      setPendingId(g.id);
      storage.save({ lastGameId: g.id });
      audio.click();
    } catch (e) { setError(e.message); }
  }, [game]);

  const setActiveTheme = useCallback(async (theme) => {
    try {
      const p = await api.setActiveTheme(playerId, theme);
      setProfile(p);
      audio.click();
    } catch (e) { setError(e.message); }
  }, [playerId]);

  const renamePlayer = useCallback(async (name) => {
    try {
      const p = await api.renameProfile(playerId, name);
      setProfile(p);
      storage.save({ name });
    } catch (e) { setError(e.message); }
  }, [playerId]);

  const updateSettings = useCallback((patch) => setSettings((s) => ({ ...s, ...patch })), []);

  const value = useMemo(() => ({
    playerId, profile, stats, themes, achievements, settings,
    game, loading, error, toasts, hasPending: !!pendingId,
    startGame, loadPending, sendMove, restart,
    setActiveTheme, renamePlayer, updateSettings,
    refreshStats, refreshThemes, refreshAchievements, refreshProfile,
    pushToast
  }), [playerId, profile, stats, themes, achievements, settings, game, loading, error,
       toasts, pendingId, startGame, loadPending, sendMove, restart, setActiveTheme,
       renamePlayer, updateSettings, refreshStats, refreshThemes, refreshAchievements,
       refreshProfile, pushToast]);

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}
