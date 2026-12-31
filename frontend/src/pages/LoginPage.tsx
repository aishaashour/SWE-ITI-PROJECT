import { Link, useLocation } from 'react-router';
import { ApiError } from '../api/auth';
import { useAuth } from '../auth/AuthContext';
import { Field, FormError, SubmitButton } from '../forms/Field';
import { useForm } from '../forms/useForm';
import { checkCurrentPassword, checkEmail } from '../forms/validation';
import { AuthLayout } from '../layout/AuthLayout';

export function LoginPage() {
  const { login, expired } = useAuth();
  const { state } = useLocation();

  const form = useForm({
    initial: { email: (state?.email as string) ?? '', password: '' },
    validate: ({ email, password }) => ({ email: checkEmail(email), password: checkCurrentPassword(password) }),
    submit: async ({ email, password }) => {
      try {
        // GuestOnly moves on to the right dashboard once the session exists.
        await login(email.trim(), password);
      } catch (error) {
        if (error instanceof ApiError && error.status === 401) {
          throw new ApiError(401, "That email and password don't match an active account. Check both and try again.");
        }
        throw error;
      }
    },
  });

  return (
    <AuthLayout title="Log in">
      {expired && (
        <p className="notice" role="status">
          Your session ended. Log in again to continue.
        </p>
      )}
      {!expired && !form.formError && state?.notice && (
        <p className="notice success" role="status">
          {state.notice}
        </p>
      )}
      <form onSubmit={form.onSubmit} noValidate>
        <FormError message={form.formError} />
        <Field label="Email" type="email" autoComplete="email" {...form.field('email')} />
        <Field label="Password" type="password" autoComplete="current-password" {...form.field('password')} />
        <SubmitButton busy={form.submitting} busyLabel="Logging in…">
          Log in
        </SubmitButton>
      </form>
      <p className="links">
        <Link to="/forgot-password">Reset a forgotten password</Link>
        <Link to="/register">Create an account</Link>
      </p>
    </AuthLayout>
  );
}
