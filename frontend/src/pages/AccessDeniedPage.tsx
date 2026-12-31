import { Link } from 'react-router';
import { useAuth } from '../auth/AuthContext';
import { ROLE_HOME, ROLE_LABEL } from '../auth/roles';

export function AccessDeniedPage() {
  const role = useAuth().session!.user.role;
  return (
    <>
      <title>Access denied · Gym Management</title>
      <h1>Access denied</h1>
      <p className="intro">This page isn't available to the {ROLE_LABEL[role]} role.</p>
      <Link className="button primary" to={ROLE_HOME[role]}>
        Open my dashboard
      </Link>
    </>
  );
}
