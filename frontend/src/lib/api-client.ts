// API Configuration
const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost';

export const API_ENDPOINTS = {
  auth: `${API_BASE_URL}:8081/auth`,
  users: `${API_BASE_URL}:8082/users`,
  workouts: `${API_BASE_URL}:8083/workouts`,
  marketplace: `${API_BASE_URL}:8084/products`,
  chatbot: `${API_BASE_URL}:8085/chatbot`,
} as const;

// Token management
export const TokenStorage = {
  getAccessToken: (): string | null => {
    if (typeof window === 'undefined') return null;
    return localStorage.getItem('accessToken');
  },

  getRefreshToken: (): string | null => {
    if (typeof window === 'undefined') return null;
    return localStorage.getItem('refreshToken');
  },

  setTokens: (accessToken: string, refreshToken: string): void => {
    if (typeof window === 'undefined') return;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);
  },

  clearTokens: (): void => {
    if (typeof window === 'undefined') return;
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    localStorage.removeItem('userId');
  },

  getUserId: (): string | null => {
    if (typeof window === 'undefined') return null;
    return localStorage.getItem('userId');
  },

  setUserId: (userId: string): void => {
    if (typeof window === 'undefined') return;
    localStorage.setItem('userId', userId);
  },
};

// API Error class
export class ApiError extends Error {
  constructor(
    public status: number,
    public statusText: string,
    public data?: any
  ) {
    super(`API Error: ${status} ${statusText}`);
    this.name = 'ApiError';
  }
}

// Generic fetch wrapper with auth
export async function apiFetch<T>(
  url: string,
  options: RequestInit = {}
): Promise<T> {
  const accessToken = TokenStorage.getAccessToken();

  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string>),
  };

  // Add auth header if token exists
  if (accessToken) {
    headers['Authorization'] = `Bearer ${accessToken}`;
  }

  const response = await fetch(url, {
    ...options,
    headers,
  });

  // Handle 401 - token might be expired
  if (response.status === 401) {
    // Try to refresh token
    const refreshed = await refreshAccessToken();
    if (refreshed) {
      // Retry the request with new token
      const newToken = TokenStorage.getAccessToken();
      if (newToken) {
        headers['Authorization'] = `Bearer ${newToken}`;
        const retryResponse = await fetch(url, {
          ...options,
          headers,
        });

        if (!retryResponse.ok) {
          throw new ApiError(
            retryResponse.status,
            retryResponse.statusText,
            await retryResponse.json().catch(() => null)
          );
        }

        return retryResponse.json();
      }
    }

    // If refresh failed, clear tokens and throw error
    TokenStorage.clearTokens();
    throw new ApiError(401, 'Unauthorized', { message: 'Session expired' });
  }

  if (!response.ok) {
    throw new ApiError(
      response.status,
      response.statusText,
      await response.json().catch(() => null)
    );
  }

  return response.json();
}

// Refresh access token
async function refreshAccessToken(): Promise<boolean> {
  const refreshToken = TokenStorage.getRefreshToken();
  if (!refreshToken) return false;

  try {
    const response = await fetch(`${API_ENDPOINTS.auth}/token/refresh`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ refreshToken }),
    });

    if (!response.ok) return false;

    const data = await response.json();
    TokenStorage.setTokens(data.accessToken, data.refreshToken);
    return true;
  } catch (error) {
    return false;
  }
}
