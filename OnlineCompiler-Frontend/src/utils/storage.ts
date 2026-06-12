import type { User } from '@/types/model';

const TOKEN_KEY = 'online_compiler_token';
const USER_KEY = 'online_compiler_user';

export const storage = {
  getToken: (): string | null => {
    try {
      return localStorage.getItem(TOKEN_KEY);
    } catch {
      return null;
    }
  },

  setToken: (token: string): void => {
    try {
      localStorage.setItem(TOKEN_KEY, token);
    } catch {
      console.error('Failed to set token');
    }
  },

  removeToken: (): void => {
    try {
      localStorage.removeItem(TOKEN_KEY);
    } catch {
      console.error('Failed to remove token');
    }
  },

  getUser: (): User | null => {
    try {
      const user = localStorage.getItem(USER_KEY);
      return user ? JSON.parse(user) : null;
    } catch {
      return null;
    }
  },

  setUser: (user: User): void => {
    try {
      localStorage.setItem(USER_KEY, JSON.stringify(user));
    } catch {
      console.error('Failed to set user');
    }
  },

  removeUser: (): void => {
    try {
      localStorage.removeItem(USER_KEY);
    } catch {
      console.error('Failed to remove user');
    }
  },

  clear: (): void => {
    try {
      localStorage.clear();
    } catch {
      console.error('Failed to clear storage');
    }
  },
};
