import { act, render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { afterEach, beforeEach, describe, expect, test, vi } from 'vitest';
import type { Role } from './api/auth';
import { App } from './App';
import { AuthProvider } from './auth/AuthContext';

const fetchMock = vi.fn<typeof fetch>();

beforeEach(() => {
  fetchMock.mockReset();
  vi.stubGlobal('fetch', fetchMock);
});

afterEach(() => {
  vi.useRealTimers();
  vi.unstubAllGlobals();
});

function reply(status: number, body?: unknown) {
  fetchMock.mockResolvedValueOnce(new Response(body === undefined ? null : JSON.stringify(body), { status }));
}

function open(path: string) {
  render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider>
        <App />
      </AuthProvider>
    </MemoryRouter>,
  );
}

const user = (role: Role) => ({ id: 1, fullName: 'Dev User', email: 'dev@gym.local', role, status: 'ACTIVE' });

function signInAs(role: Role, lifetimeMs = 60_000) {
  sessionStorage.setItem(
    'gym.session',
    JSON.stringify({ token: 'jwt', expiresAt: Date.now() + lifetimeMs, user: user(role) }),
  );
}

function lastRequest() {
  const [url, init] = fetchMock.mock.lastCall!;
  return { url, headers: init!.headers as Record<string, string>, body: JSON.parse((init!.body as string) ?? 'null') };
}

const heading = (name: string) => screen.findByRole('heading', { name });
const click = (name: string) => userEvent.click(screen.getByRole('button', { name }));

describe('login and roles', () => {
  test.each<[Role, string]>([
    ['ADMIN', 'Administrator dashboard'],
    ['COACH', 'Coach dashboard'],
    ['CLIENT', 'Client dashboard'],
  ])('%s lands on their own dashboard', async (role, title) => {
    reply(200, { accessToken: 'jwt', tokenType: 'Bearer', expiresInSeconds: 3600, user: user(role) });
    open('/');
    await userEvent.type(screen.getByLabelText('Email'), ' dev@gym.local ');
    await userEvent.type(screen.getByLabelText('Password'), 'password123');
    await click('Log in');

    expect(await heading(title)).toBeVisible();
    expect(lastRequest()).toMatchObject({
      url: '/api/auth/login',
      body: { email: 'dev@gym.local', password: 'password123' },
    });
  });

  test('wrong credentials show an error and keep the email', async () => {
    reply(401, { status: 401, message: 'Invalid email or password' });
    open('/login');
    await userEvent.type(screen.getByLabelText('Email'), 'dev@gym.local');
    await userEvent.type(screen.getByLabelText('Password'), 'nope');
    await click('Log in');

    expect(await screen.findByRole('alert')).toHaveTextContent("don't match an active account");
    expect(screen.getByLabelText('Email')).toHaveValue('dev@gym.local');
  });

  test('an unreachable server is explained', async () => {
    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'));
    open('/login');
    await userEvent.type(screen.getByLabelText('Email'), 'dev@gym.local');
    await userEvent.type(screen.getByLabelText('Password'), 'password123');
    await click('Log in');
    expect(await screen.findByRole('alert')).toHaveTextContent("can't reach the server");
  });

  test('a role cannot open another role’s page', async () => {
    signInAs('CLIENT');
    open('/admin');
    expect(await heading('Access denied')).toBeVisible();
  });

  test('a guest is sent to login, then to the page they asked for', async () => {
    reply(200, { accessToken: 'jwt', tokenType: 'Bearer', expiresInSeconds: 3600, user: user('COACH') });
    open('/account/password');
    expect(await heading('Log in')).toBeVisible();
    await userEvent.type(screen.getByLabelText('Email'), 'dev@gym.local');
    await userEvent.type(screen.getByLabelText('Password'), 'password123');
    await click('Log in');
    expect(await heading('Change password')).toBeVisible();
  });

  test('logout clears the session', async () => {
    signInAs('ADMIN');
    reply(200, { message: 'Logged out successfully' });
    open('/admin');
    await click('Log out');
    expect(await heading('Log in')).toBeVisible();
    expect(sessionStorage.getItem('gym.session')).toBeNull();
    expect(screen.queryByText(/session ended/)).not.toBeInTheDocument();
  });

  test('the session ends when the token expires', async () => {
    vi.useFakeTimers();
    signInAs('ADMIN', 5_000);
    open('/admin');
    act(() => vi.advanceTimersByTime(5_000));
    expect(screen.getByText(/session ended/)).toBeVisible();
  });
});

describe('register', () => {
  async function fill() {
    await userEvent.click(screen.getByRole('radio', { name: /Coach/ }));
    await userEvent.type(screen.getByLabelText('Full name'), 'Sara Ali');
    await userEvent.type(screen.getByLabelText('Email'), 'sara@gym.local');
    await userEvent.type(screen.getByLabelText('Phone'), '01000000009');
    await userEvent.type(screen.getByLabelText('Password'), 'password123');
  }

  test('sends the chosen role and continues to login with the email filled in', async () => {
    reply(201, { ...user('COACH'), email: 'sara@gym.local' });
    open('/register');
    await fill();
    await click('Create account');

    expect(await screen.findByText(/account is ready/)).toBeVisible();
    expect(screen.getByLabelText('Email')).toHaveValue('sara@gym.local');
    expect(lastRequest().body).toEqual({
      fullName: 'Sara Ali',
      email: 'sara@gym.local',
      phone: '01000000009',
      password: 'password123',
      role: 'COACH',
    });
  });

  test('a taken email is reported on the email field', async () => {
    reply(409, { status: 409, message: 'An account with this email already exists' });
    open('/register');
    await fill();
    await click('Create account');
    await waitFor(() => expect(screen.getByLabelText('Email')).toHaveAccessibleDescription(/already has an account/));
    expect(screen.getByLabelText('Email')).toHaveFocus();
  });

  test('server field errors appear on their fields', async () => {
    reply(400, { status: 400, message: 'Request validation failed', fieldErrors: { phone: 'Phone is required' } });
    open('/register');
    await fill();
    await click('Create account');
    await waitFor(() => expect(screen.getByLabelText('Phone')).toHaveAccessibleDescription('Phone is required'));
  });

  test('errors wait for blur, clear on edit, and submit focuses the first invalid field', async () => {
    open('/register');
    const email = screen.getByLabelText('Email');
    await userEvent.type(email, 'sara');
    expect(email).not.toHaveAttribute('aria-invalid');
    await userEvent.tab();
    expect(email).toHaveAttribute('aria-invalid', 'true');
    await userEvent.type(email, '@');
    expect(email).not.toHaveAttribute('aria-invalid');

    await click('Create account');
    expect(screen.getByLabelText('Full name')).toHaveFocus();
    expect(fetchMock).not.toHaveBeenCalled();
  });
});

describe('passwords', () => {
  async function change(current: string, next: string) {
    await userEvent.type(screen.getByLabelText('Current password'), current);
    await userEvent.type(screen.getByLabelText('New password'), next);
    await click('Save new password');
  }

  test('change sends the token and confirms', async () => {
    signInAs('CLIENT');
    reply(200, { message: 'Password changed successfully' });
    open('/account/password');
    await change('password123', 'password456');
    expect(await screen.findByRole('status')).toHaveTextContent('Your password is changed');
    expect(lastRequest().headers.Authorization).toBe('Bearer jwt');
    expect(screen.getByLabelText('New password')).toHaveValue('');
  });

  test('change reports a wrong current password on its field', async () => {
    signInAs('CLIENT');
    reply(400, { status: 400, message: 'Current password is invalid' });
    open('/account/password');
    await change('wrong-one', 'password456');
    await waitFor(() =>
      expect(screen.getByLabelText('Current password')).toHaveAccessibleDescription(/doesn't match/),
    );
  });

  test('change rejects reusing the current password', async () => {
    signInAs('CLIENT');
    open('/account/password');
    await change('password123', 'password123');
    expect(screen.getByLabelText('New password')).toHaveAccessibleDescription(/different/);
    expect(fetchMock).not.toHaveBeenCalled();
  });

  test('a rejected token ends the session', async () => {
    signInAs('CLIENT');
    reply(401);
    open('/account/password');
    await change('password123', 'password456');
    expect(await screen.findByText(/session ended/)).toBeVisible();
  });

  test('forgot does not reveal whether the account exists', async () => {
    reply(200, { message: 'If the email exists, a password reset link has been generated.' });
    open('/forgot-password');
    await userEvent.type(screen.getByLabelText('Email'), 'who@gym.local');
    await click('Request reset link');
    expect(await screen.findByRole('status')).toHaveTextContent('If who@gym.local has an account');
  });

  test('reset sends the token from the link and returns to login', async () => {
    reply(200, { message: 'Password has been reset successfully' });
    open('/reset-password?token=abc-123');
    await userEvent.type(screen.getByLabelText('New password'), 'password456');
    await click('Save new password');
    expect(await screen.findByText(/Log in with the new one/)).toBeVisible();
    expect(lastRequest().body).toEqual({ token: 'abc-123', newPassword: 'password456' });
  });

  test('a used, expired or missing link offers a new one', async () => {
    reply(400, { status: 400, message: 'Invalid or expired token' });
    open('/reset-password?token=old');
    await userEvent.type(screen.getByLabelText('New password'), 'password456');
    await click('Save new password');
    expect(await screen.findByRole('link', { name: 'Request a new link' })).toBeVisible();
  });
});
