import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { authApi, type AuthUser } from '../api/auth';
import { loadSession, saveSession, toSession, type Session } from './session';

interface AuthValue {
  session: Session | null;
  /** True after the session ended without the user logging out. */
  expired: boolean;
  login: (email: string, password: string) => Promise<AuthUser>;
  logout: () => void;
  expire: () => void;
}

const AuthContext = createContext<AuthValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(loadSession);
  const [expired, setExpired] = useState(false);

  const end = useCallback((didExpire: boolean) => {
    saveSession(null);
    setSession(null);
    setExpired(didExpire);
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    const next = toSession(await authApi.login(email, password));
    saveSession(next);
    setSession(next);
    setExpired(false);
    return next.user;
  }, []);

  const logout = useCallback(() => {
    // The JWT is stateless: dropping it is the logout. The call only informs the server.
    if (session) authApi.logout(session.token).catch(() => {});
    end(false);
  }, [session, end]);

  const expire = useCallback(() => end(true), [end]);

  useEffect(() => {
    if (!session) return;
    const timer = setTimeout(expire, session.expiresAt - Date.now());
    return () => clearTimeout(timer);
  }, [session, expire]);

  const value = useMemo(
    () => ({ session, expired, login, logout, expire }),
    [session, expired, login, logout, expire],
  );
  return <AuthContext value={value}>{children}</AuthContext>;
}

export function useAuth(): AuthValue {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used inside AuthProvider');
  return value;
}
