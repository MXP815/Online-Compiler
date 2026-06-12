export type ThemeName = 'cute-light' | 'cute-dark' | 'ocean-blue' | 'forest-green' | 'sunset-orange';

export interface ThemeConfig {
  name: ThemeName;
  displayName: string;
  description: string;
  primaryColor: string;
  secondaryColor: string;
  backgroundColor: string;
  textColor: string;
  borderColor: string;
  gradientStart: string;
  gradientEnd: string;
  accentColor: string;
  successColor: string;
  warningColor: string;
  errorColor: string;
}

export const themes: Record<ThemeName, ThemeConfig> = {
  'cute-light': {
    name: 'cute-light',
    displayName: '可爱粉',
    description: '粉紫色渐变的可爱主题',
    primaryColor: '#ec4899',
    secondaryColor: '#a855f7',
    backgroundColor: '#fff0f5',
    textColor: '#1f2937',
    borderColor: '#fbcfe8',
    gradientStart: '#fdf2f8',
    gradientEnd: '#fae8ff',
    accentColor: '#f472b6',
    successColor: '#10b981',
    warningColor: '#f59e0b',
    errorColor: '#ef4444',
  },
  'cute-dark': {
    name: 'cute-dark',
    displayName: '暗黑粉',
    description: '深色背景配粉色点缀',
    primaryColor: '#f472b6',
    secondaryColor: '#c084fc',
    backgroundColor: '#1e1b4b',
    textColor: '#fdf2f8',
    borderColor: '#4c1d95',
    gradientStart: '#312e81',
    gradientEnd: '#1e1b4b',
    accentColor: '#ec4899',
    successColor: '#34d399',
    warningColor: '#fbbf24',
    errorColor: '#f87171',
  },
  'ocean-blue': {
    name: 'ocean-blue',
    displayName: '海洋蓝',
    description: '清新的海洋蓝色主题',
    primaryColor: '#0ea5e9',
    secondaryColor: '#06b6d4',
    backgroundColor: '#f0f9ff',
    textColor: '#0c4a6e',
    borderColor: '#7dd3fc',
    gradientStart: '#ecfeff',
    gradientEnd: '#f0f9ff',
    accentColor: '#38bdf8',
    successColor: '#22c55e',
    warningColor: '#f59e0b',
    errorColor: '#ef4444',
  },
  'forest-green': {
    name: 'forest-green',
    displayName: '森林绿',
    description: '自然清新的绿色主题',
    primaryColor: '#22c55e',
    secondaryColor: '#10b981',
    backgroundColor: '#f0fdf4',
    textColor: '#14532d',
    borderColor: '#bbf7d0',
    gradientStart: '#f0fdf4',
    gradientEnd: '#ecfdf5',
    accentColor: '#4ade80',
    successColor: '#16a34a',
    warningColor: '#ca8a04',
    errorColor: '#dc2626',
  },
  'sunset-orange': {
    name: 'sunset-orange',
    displayName: '夕阳橙',
    description: '温暖的橙红色主题',
    primaryColor: '#f97316',
    secondaryColor: '#ef4444',
    backgroundColor: '#fff7ed',
    textColor: '#7c2d12',
    borderColor: '#fed7aa',
    gradientStart: '#fff7ed',
    gradientEnd: '#ffedd5',
    accentColor: '#fb923c',
    successColor: '#22c55e',
    warningColor: '#eab308',
    errorColor: '#dc2626',
  },
};

export const getTheme = (name: ThemeName): ThemeConfig => {
  return themes[name] || themes['cute-light'];
};

export const getThemeNames = (): ThemeName[] => {
  return Object.keys(themes) as ThemeName[];
};
