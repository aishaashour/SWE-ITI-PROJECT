import type { AuthUser, LoginResponse } from '../api/auth';

export interface Session {
  token: string;
  expiresAt: number;
  user: AuthUser;
}

const KEY = 'gym.session';

export function toSession(response: LoginResponse): Session {
  return {
    token: response.accessToken,
    expiresAt: Date.now() + response.expiresInSeconds * 1000,
    user: response.user,
  };
}

// sessionStorage survives a refresh but is cleared when the tab closes.
export function loadSession(): Session | null {
  try {
    const session = JSON.parse(sessionStorage.getItem(KEY) ?? 'null') as Session | null;
    if (session?.token && session.user?.role && session.expiresAt > Date.now()) return session;
  } catch {
    // Unreadable data is treated as signed out.
  }
  sessionStorage.removeItem(KEY);
  return null;
}

export function saveSession(session: Session | null) {
  if (session) sessionStorage.setItem(KEY, JSON.stringify(session));
  else sessionStorage.removeItem(KEY);
}
