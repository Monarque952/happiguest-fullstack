'use client';

import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
} from 'react';
import { apiClient } from '@/lib/api/client';
import { authService } from '@/lib/api/auth.service';
import { LoginRequest, PublicUser, UserRole } from '@/types/auth.types';

export interface AuthContextValue {
  user: PublicUser | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (req: LoginRequest) => Promise<void>;
  logout: () => Promise<void>;
  refreshUser: () => Promise<PublicUser | null>;
  hasRole: (roles: UserRole | UserRole[]) => boolean;
  mustChangePassword: boolean;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<PublicUser | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);

  const refreshUser = useCallback(async (): Promise<PublicUser | null> => {
    try {
      if (!apiClient.getAccessToken()) {
        setUser(null);
        return null;
      }
      const currentUser = await authService.getCurrentUser();
      setUser(currentUser);
      return currentUser;
    } catch {
      setUser(null);
      return null;
    }
  }, []);

  useEffect(() => {
    let mounted = true;

    const restore = async () => {
      setIsLoading(true);
      if (apiClient.getAccessToken()) {
        try {
          const u = await authService.getCurrentUser();
          if (mounted) setUser(u);
        } catch {
          if (mounted) setUser(null);
        }
      }
      if (mounted) setIsLoading(false);
    };

    restore();

    const unsubscribe = apiClient.onSessionChange((authenticated) => {
      if (!authenticated) {
        setUser(null);
      }
    });

    return () => {
      mounted = false;
      unsubscribe();
    };
  }, []);

  const login = useCallback(
    async (req: LoginRequest): Promise<void> => {
      setIsLoading(true);
      try {
        const response = await authService.login(req);
        setUser(response.user);
      } finally {
        setIsLoading(false);
      }
    },
    []
  );

  const logout = useCallback(async (): Promise<void> => {
    try {
      await authService.logout();
    } finally {
      setUser(null);
    }
  }, []);

  const hasRole = useCallback(
    (roles: UserRole | UserRole[]): boolean => {
      if (!user) return false;
      const targetRoles = Array.isArray(roles) ? roles : [roles];
      return targetRoles.includes(user.role);
    },
    [user]
  );

  const value: AuthContextValue = {
    user,
    isAuthenticated: Boolean(user && user.active),
    isLoading,
    login,
    logout,
    refreshUser,
    hasRole,
    mustChangePassword: Boolean(user?.mustChangePassword),
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
