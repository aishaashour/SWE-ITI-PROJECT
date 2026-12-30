import { Navigate, Outlet, useLocation } from 'react-router';
import type { Role } from '../api/auth';
import { AccessDeniedPage } from '../pages/AccessDeniedPage';
import { useAuth } from './AuthContext';
import { destinationAfterLogin, ROLE_HOME } from './roles';

// These guards only decide what to show. The backend must still check every request.

export function RequireAuth() {
  const { session } = useAuth();
  const location = useLocation();
  if (!session) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  return <Outlet />;
}

export function RequireRole({ role }: { role: Role }) {
  const { session } = useAuth();
  return session?.user.role === role ? <Outlet /> : <AccessDeniedPage />;
}

export function GuestOnly() {
  const { session } = useAuth();
  const location = useLocation();
  if (session) return <Navigate to={destinationAfterLogin(session.user.role, location.state?.from)} replace />;
  return <Outlet />;
}

export function HomeRedirect() {
  const { session } = useAuth();
  return <Navigate to={session ? ROLE_HOME[session.user.role] : '/login'} replace />;
}
