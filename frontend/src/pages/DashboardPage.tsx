import { useAuth } from '../auth/AuthContext';
import { ROLE_LABEL } from '../auth/roles';

/** Landing page of every role. Each role's features (gyms, classes, bookings) plug in here later. */
export function DashboardPage() {
  const user = useAuth().session!.user;
  const role = ROLE_LABEL[user.role];

  return (
    <>
      <title>{`${role} dashboard · Gym Management`}</title>
      <h1>{role} dashboard</h1>
      <p className="intro">Logged in as {user.fullName}.</p>
      <dl className="summary">
        <div>
          <dt>Email</dt>
          <dd>{user.email}</dd>
        </div>
        <div>
          <dt>Role</dt>
          <dd>{role}</dd>
        </div>
        <div>
          <dt>Account</dt>
          <dd>{user.status === 'ACTIVE' ? 'Active' : 'Disabled'}</dd>
        </div>
      </dl>
    </>
  );
}
