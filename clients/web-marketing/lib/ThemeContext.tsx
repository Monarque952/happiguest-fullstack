'use client';

import React, { createContext, useContext, useEffect, useState } from 'react';

export interface ThemeOption {
  id: string;
  name: string;
  hex: string;
  rgb: string;
  hoverHex: string;
  lightBg: string;
}

export const THEME_OPTIONS: ThemeOption[] = [
  {
    id: 'violet',
    name: 'Violet HappiGuest',
    hex: '#5a45fe',
    rgb: '90, 69, 254',
    hoverHex: '#4834e0',
    lightBg: 'rgba(90, 69, 254, 0.08)',
  },
  {
    id: 'bleu',
    name: 'Bleu Prestige',
    hex: '#0284c7',
    rgb: '2, 132, 199',
    hoverHex: '#0369a1',
    lightBg: 'rgba(2, 132, 199, 0.08)',
  },
  {
    id: 'ambre',
    name: 'Or & Ambre',
    hex: '#d97706',
    rgb: '217, 119, 6',
    hoverHex: '#b45309',
    lightBg: 'rgba(217, 119, 6, 0.08)',
  },
  {
    id: 'emeraude',
    name: 'Émeraude Gala',
    hex: '#059669',
    rgb: '5, 150, 105',
    hoverHex: '#047857',
    lightBg: 'rgba(5, 150, 105, 0.08)',
  },
  {
    id: 'rubis',
    name: 'Rose Rubis',
    hex: '#db2777',
    rgb: '219, 39, 119',
    hoverHex: '#be185d',
    lightBg: 'rgba(219, 39, 119, 0.08)',
  },
];

const STORAGE_KEY = 'happiguest_theme_selection';

function applyCssVars(theme: ThemeOption) {
  if (typeof document !== 'undefined') {
    const root = document.documentElement;
    root.style.setProperty('--theme-color', theme.hex);
    root.style.setProperty('--theme-color-hover', theme.hoverHex);
    root.style.setProperty('--theme-color-rgb', theme.rgb);
    root.style.setProperty('--theme-color-light', theme.lightBg);
  }
}

function getStoredTheme(): ThemeOption | null {
  if (typeof window !== 'undefined') {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        const found = THEME_OPTIONS.find(
          t => t.id === saved || t.hex.toLowerCase() === saved.toLowerCase()
        );
        if (found) {
          return found;
        }
      }
    } catch {
      // ignore
    }
  }
  return null;
}

interface ThemeContextType {
  currentTheme: ThemeOption;
  setThemeById: (idOrHex: string) => void;
  themeOptions: ThemeOption[];
}

const ThemeContext = createContext<ThemeContextType>({
  currentTheme: THEME_OPTIONS[0],
  setThemeById: () => {},
  themeOptions: THEME_OPTIONS,
});

export function ThemeProvider({ children }: { children: React.ReactNode }) {
  // Keep the first client render identical to the server render. The saved
  // preference is applied after mount to avoid a hydration mismatch.
  const [currentTheme, setCurrentTheme] = useState<ThemeOption>(THEME_OPTIONS[0]);

  useEffect(() => {
    const storedTheme = getStoredTheme();
    if (storedTheme) {
      const timer = window.setTimeout(() => setCurrentTheme(storedTheme), 0);
      return () => window.clearTimeout(timer);
    }
  }, []);

  useEffect(() => {
    applyCssVars(currentTheme);
  }, [currentTheme]);

  const setThemeById = (idOrHex: string) => {
    const found = THEME_OPTIONS.find(
      t => t.id === idOrHex || t.hex.toLowerCase() === idOrHex.toLowerCase()
    );
    if (found) {
      setCurrentTheme(found);
      try {
        localStorage.setItem(STORAGE_KEY, found.id);
      } catch {
        // ignore
      }
    }
  };

  return (
    <ThemeContext.Provider value={{ currentTheme, setThemeById, themeOptions: THEME_OPTIONS }}>
      {children}
    </ThemeContext.Provider>
  );
}

export function useTheme() {
  return useContext(ThemeContext);
}
