import React from 'react';
import { Routes, Route } from 'react-router-dom';
import MainMenu from './pages/MainMenu';
import GamePage from './pages/GamePage';
import SettingsPage from './pages/SettingsPage';
import StatsPage from './pages/StatsPage';
import ThemesPage from './pages/ThemesPage';
import ParticleField from './components/ParticleField';
import AchievementToast from './components/AchievementToast';
import useSound from './hooks/useSound';

export default function App() {
  useSound(); // bind audio prefs to context once
  return (
    <>
      <ParticleField />
      <AchievementToast />
      <Routes>
        <Route path="/" element={<MainMenu />} />
        <Route path="/play" element={<GamePage />} />
        <Route path="/settings" element={<SettingsPage />} />
        <Route path="/stats" element={<StatsPage />} />
        <Route path="/themes" element={<ThemesPage />} />
        <Route path="*" element={<MainMenu />} />
      </Routes>
    </>
  );
}
