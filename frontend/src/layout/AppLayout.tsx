import { NavLink, Outlet } from 'react-router';
import { useAuth } from '../auth/AuthContext';
import { ROLE_HOME } from '../auth/roles';

export function AppLayout() {
  const { session, logout } = useAuth();
  if (!session) return null;

  return (
    <>
      <header className="topbar">
        <span className="brand">Gym Management</span>
        <nav aria-label="Main">
          <NavLink to={ROLE_HOME[session.user.role]}>Dashboard</NavLink>
          <NavLink to="/account/password">Change password</NavLink>
        </nav>
        <button type="button" className="button" onClick={logout}>
          Log out
        </button>
      </header>
      <main className="page">
        <Outlet />
      </main>
    </>
  );
}
