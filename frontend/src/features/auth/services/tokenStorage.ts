const TOKEN_KEY = "family-manager-access-token";

export const tokenStorage = {
  getToken(): string | null {
    return sessionStorage.getItem(TOKEN_KEY);
  },

  setToken(token: string): void {
    sessionStorage.setItem(TOKEN_KEY, token);
  },

  clearToken(): void {
    sessionStorage.removeItem(TOKEN_KEY);
  },

  hasToken(): boolean {
    return Boolean(this.getToken());
  },
};
