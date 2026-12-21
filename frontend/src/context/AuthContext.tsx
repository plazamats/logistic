import React, { createContext, useContext, useState } from 'react';
import { api } from '../api/client';
import type { AuthResponse, UserSummary } from '../types';

interface AuthContextValue {
  user: UserSummary | null;
  login: (email: string, password: string) => Promise<void>;
  register: (payload: Record<string, string>) => Promise<void>;
  logout: () => Promise<void>;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserSummary | null>(() => {
    const raw = localStorage.getItem('logistiq_user');
    return raw ? JSON.parse(raw) : null;
  });

  const persistSession = (data: AuthResponse) => {
    localStorage.setItem('logistiq_access_token', data.accessToken);
    localStorage.setItem('logistiq_refresh_token', data.refreshToken);
    localStorage.setItem('logistiq_user', JSON.stringify(data.user));
    setUser(data.user);
  };

  const login = async (email: string, password: string) => {
    const { data } = await api.post<AuthResponse>('/auth/login', { email, password });
    persistSession(data);
  };

  const register = async (payload: Record<string, string>) => {
    const { data } = await api.post<AuthResponse>('/auth/register', payload);
    persistSession(data);
  };

  const logout = async () => {
    const refreshToken = localStorage.getItem('logistiq_refresh_token');
    try {
      await api.post('/auth/logout', { refreshToken });
    } catch {
      // ignore network errors on logout
    }
    localStorage.removeItem('logistiq_access_token');
    localStorage.removeItem('logistiq_refresh_token');
    localStorage.removeItem('logistiq_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
