import React, { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react';
import { themes, type ThemeName, type ThemeConfig } from '@/config/themes';

interface ThemeContextType {
  currentTheme: ThemeConfig;
  themeName: ThemeName;
  setTheme: (themeName: ThemeName) => void;
  availableThemes: ThemeConfig[];
}

const ThemeContext = createContext<ThemeContextType | undefined>(undefined);

const THEME_STORAGE_KEY = 'online-compiler-theme';

export const ThemeProvider: React.FC<{ children: ReactNode }> = ({ children }) => {
  const [themeName, setThemeName] = useState<ThemeName>(() => {
    const stored = localStorage.getItem(THEME_STORAGE_KEY) as ThemeName;
    return stored || 'cute-light';
  });

  useEffect(() => {
    localStorage.setItem(THEME_STORAGE_KEY, themeName);
    const theme = themes[themeName];
    
    // 设置CSS变量
    document.documentElement.style.setProperty('--primary-color', theme.primaryColor);
    document.documentElement.style.setProperty('--secondary-color', theme.secondaryColor);
    document.documentElement.style.setProperty('--bg-color', theme.backgroundColor);
    document.documentElement.style.setProperty('--text-color', theme.textColor);
    document.documentElement.style.setProperty('--border-color', theme.borderColor);
    document.documentElement.style.setProperty('--gradient-start', theme.gradientStart);
    document.documentElement.style.setProperty('--gradient-end', theme.gradientEnd);
    document.documentElement.style.setProperty('--accent-color', theme.accentColor);
    document.documentElement.style.setProperty('--success-color', theme.successColor);
    document.documentElement.style.setProperty('--warning-color', theme.warningColor);
    document.documentElement.style.setProperty('--error-color', theme.errorColor);
  }, [themeName]);

  const setTheme = useCallback((newTheme: ThemeName) => {
    setThemeName(newTheme);
  }, []);

  const availableThemes = Object.values(themes);

  return (
    <ThemeContext.Provider value={{
      currentTheme: themes[themeName],
      themeName,
      setTheme,
      availableThemes,
    }}>
      {children}
    </ThemeContext.Provider>
  );
};

export const useTheme = (): ThemeContextType => {
  const context = useContext(ThemeContext);
  if (!context) {
    throw new Error('useTheme must be used within a ThemeProvider');
  }
  return context;
};
