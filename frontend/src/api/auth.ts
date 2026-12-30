export type Role = 'ADMIN' | 'COACH' | 'CLIENT';

export interface AuthUser {
  id: number;
  fullName: string;
  email: string;
  role: Role;
  status: 'ACTIVE' | 'DISABLED';
}

export interface LoginResponse {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: AuthUser;
}

export interface RegisterRequest {
  fullName: string;
  email: string;
  phone: string;
  password: string;
  role: Role;
}

export interface MessageResponse {
  message: string;
}

export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;

  constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

const UNREACHABLE = "We can't reach the server, so nothing was saved. Check your connection and try again.";
const SERVER_FAILED = 'Something went wrong on our side and nothing was saved. Try again in a moment.';

async function post<T>(path: string, body?: unknown, token?: string): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let response: Response;
  try {
    response = await fetch(`/api/auth${path}`, {
      method: 'POST',
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0, UNREACHABLE);
  }

  // Spring Security answers 401 and 403 with an empty body.
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    const message = response.status >= 500 ? SERVER_FAILED : (data?.message ?? SERVER_FAILED);
    throw new ApiError(response.status, message, data?.fieldErrors);
  }
  return data as T;
}

export const authApi = {
  register: (request: RegisterRequest) => post<AuthUser>('/register', request),
  login: (email: string, password: string) => post<LoginResponse>('/login', { email, password }),
  logout: (token: string) => post<MessageResponse>('/logout', undefined, token),
  changePassword: (token: string, currentPassword: string, newPassword: string) =>
    post<MessageResponse>('/password/change', { currentPassword, newPassword }, token),
  forgotPassword: (email: string) => post<MessageResponse>('/password/forgot', { email }),
  resetPassword: (token: string, newPassword: string) =>
    post<MessageResponse>('/password/reset', { token, newPassword }),
};
