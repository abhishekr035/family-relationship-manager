import { useCallback, useEffect, useState, type ReactNode } from "react";
import axios from "axios";

import { authService } from "../services/authService";
import { tokenStorage } from "../services/tokenStorage";

import { AuthContext } from "./AuthContextDefinition";
import type { AuthContextValue } from "./AuthContextDefinition";
import type { AuthUser, LoginRequest, RegisterRequest } from "../types/auth";

interface AuthProviderProps {
  children: ReactNode;
}

export function AuthProvider({ children }: AuthProviderProps) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  const logout = useCallback(() => {
    tokenStorage.clearToken();
    setUser(null);
  }, []);

  const login = useCallback(async (request: LoginRequest) => {
    const response = await authService.login(request);

    tokenStorage.setToken(response.accessToken);
    setUser(response.user);
  }, []);

  const register = useCallback(async (request: RegisterRequest) => {
    const response = await authService.register(request);

    tokenStorage.setToken(response.accessToken);
    setUser(response.user);
  }, []);

  useEffect(() => {
    let isMounted = true;

    const handleUnauthorized = () => {
      if (isMounted) {
        logout();
        setIsLoading(false);
      }
    };

    window.addEventListener("auth:unauthorized", handleUnauthorized);

    async function restoreSession() {
      if (!tokenStorage.hasToken()) {
        if (isMounted) {
          setIsLoading(false);
        }
        return;
      }

      try {
        const profile = await authService.getCurrentUser();

        if (isMounted) {
          setUser(profile);
        }
      } catch (error: unknown) {
        if (axios.isAxiosError(error) && error.response?.status === 401) {
          tokenStorage.clearToken();

          if (isMounted) {
            setUser(null);
          }
        }
      } finally {
        if (isMounted) {
          setIsLoading(false);
        }
      }
    }

    void restoreSession();

    return () => {
      isMounted = false;
      window.removeEventListener("auth:unauthorized", handleUnauthorized);
    };
  }, [logout]);

  const value: AuthContextValue = {
    user,
    isAuthenticated: user !== null,
    isLoading,
    login,
    register,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
