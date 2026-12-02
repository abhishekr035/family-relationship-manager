import apiClient from "../../../services/api";
import type { ApiResponse } from "../../../types/api";

import type {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  UserProfile,
} from "../types/auth";

let currentUserRequest: Promise<UserProfile> | null = null;

export const authService = {
  async register(request: RegisterRequest): Promise<AuthResponse> {
    const response = await apiClient.post<ApiResponse<AuthResponse>>(
      "/auth/register",
      request,
    );

    return response.data.data;
  },

  async login(request: LoginRequest): Promise<AuthResponse> {
    const response = await apiClient.post<ApiResponse<AuthResponse>>(
      "/auth/login",
      request,
    );

    return response.data.data;
  },

  getCurrentUser(): Promise<UserProfile> {
    if (!currentUserRequest) {
      currentUserRequest = apiClient
        .get<ApiResponse<UserProfile>>("/users/me")
        .then(response => response.data.data)
        .finally(() => {
          currentUserRequest = null;
        });
    }

    return currentUserRequest;
  },
};
