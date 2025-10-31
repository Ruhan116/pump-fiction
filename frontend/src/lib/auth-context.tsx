'use client';

import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { TokenStorage, apiFetch, API_ENDPOINTS } from './api-client';

export interface User {
  userId: string;
  email: string;
  name: string;
  role: string;
}

export interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (data: RegisterData) => Promise<void>;
  logout: () => void;
  refreshUser: () => Promise<void>;
}

export interface RegisterData {
  email: string;
  password: string;
  name: string;
  age: number;
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  height: number;
  weight: number;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const refreshUser = useCallback(async () => {
    try {
      const userData = await apiFetch<User>(`${API_ENDPOINTS.auth}/me`);
      setUser(userData);
      TokenStorage.setUserId(userData.userId);
    } catch (error) {
      console.error('Failed to refresh user:', error);
      throw error;
    }
  }, []);

  // Check if user is logged in on mount
  useEffect(() => {
    const initAuth = async () => {
      const token = TokenStorage.getAccessToken();
      if (token) {
        try {
          await refreshUser();
        } catch (error) {
          TokenStorage.clearTokens();
        }
      }
      setIsLoading(false);
    };

    initAuth();
  }, [refreshUser]);

  const login = useCallback(async (email: string, password: string) => {
    const response = await apiFetch<{
      userId: string;
      email: string;
      name: string;
      role: string;
      accessToken: string;
      refreshToken: string;
    }>(`${API_ENDPOINTS.auth}/login`, {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });

    TokenStorage.setTokens(response.accessToken, response.refreshToken);
    TokenStorage.setUserId(response.userId);

    setUser({
      userId: response.userId,
      email: response.email,
      name: response.name,
      role: response.role,
    });
  }, []);

  const register = useCallback(async (data: RegisterData) => {
    const response = await apiFetch<{
      userId: string;
      email: string;
      name: string;
      role: string;
      accessToken: string;
      refreshToken: string;
    }>(`${API_ENDPOINTS.auth}/register`, {
      method: 'POST',
      body: JSON.stringify(data),
    });

    TokenStorage.setTokens(response.accessToken, response.refreshToken);
    TokenStorage.setUserId(response.userId);

    setUser({
      userId: response.userId,
      email: response.email,
      name: response.name,
      role: response.role,
    });

    // Create user profile in user-service
    try {
      await apiFetch(`${API_ENDPOINTS.users}`, {
        method: 'POST',
        body: JSON.stringify({
          userId: response.userId,
          email: data.email,
          name: data.name,
          age: data.age,
          gender: data.gender,
          height: data.height,
          weight: data.weight,
        }),
      });
    } catch (error) {
      console.error('Failed to create user profile:', error);
      // Don't throw - user is registered in auth service
    }
  }, []);

  const logout = useCallback(() => {
    TokenStorage.clearTokens();
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        isLoading,
        isAuthenticated: !!user,
        login,
        register,
        logout,
        refreshUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
