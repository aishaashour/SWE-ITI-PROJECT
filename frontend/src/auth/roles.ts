import type { Role } from '../api/auth';

export const ROLE_LABEL: Record<Role, string> = {
  ADMIN: 'Administrator',
  COACH: 'Coach',
  CLIENT: 'Client',
};

export const ROLE_HOME: Record<Role, string> = {
  ADMIN: '/admin',
  COACH: '/coach',
  CLIENT: '/client',
};

/** Where to go after login: the page that was asked for, unless it belongs to another role. */
export function destinationAfterLogin(role: Role, requested?: string): string {
  const home = ROLE_HOME[role];
  const isOtherRoles = Object.values(ROLE_HOME).some(
    (path) => path !== home && (requested === path || requested?.startsWith(`${path}/`)),
  );
  return requested && !isOtherRoles ? requested : home;
}
