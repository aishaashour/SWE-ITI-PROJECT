import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router';
import { ApiError, authApi } from '../api/auth';
import { useAuth } from '../auth/AuthContext';
import { Field, FormError, SubmitButton } from '../forms/Field';
import { useForm } from '../forms/useForm';
import { checkNewPassword } from '../forms/validation';
import { AuthLayout } from '../layout/AuthLayout';

export function ResetPasswordPage() {
  const [params] = useSearchParams();
  const token = params.get('token') ?? '';
  const [linkFailed, setLinkFailed] = useState(!token);
  const { logout } = useAuth();
  const navigate = useNavigate();

  const form = useForm({
    initial: { newPassword: '' },
    validate: ({ newPassword }) => ({ newPassword: checkNewPassword(newPassword) }),
    submit: async ({ newPassword }) => {
      try {
        await authApi.resetPassword(token, newPassword);
      } catch (error) {
        if (error instanceof ApiError && error.status === 400 && !error.fieldErrors.newPassword) {
          setLinkFailed(true);
          return;
        }
        throw error;
      }
      logout();
      navigate('/login', { replace: true, state: { notice: 'Your password is changed. Log in with the new one.' } });
    },
  });

  if (linkFailed) {
    return (
      <AuthLayout title="This link no longer works">
        <p className="intro">
          Reset links work once and expire after 30 minutes. Your password hasn't changed. Request a new link to
          continue.
        </p>
        <Link className="button primary" to="/forgot-password">
          Request a new link
        </Link>
        <p className="links">
          <Link to="/login">Back to login</Link>
        </p>
      </AuthLayout>
    );
  }

  return (
    <AuthLayout title="Choose a new password">
      <form onSubmit={form.onSubmit} noValidate>
        <FormError message={form.formError} />
        <Field
          label="New password"
          type="password"
          autoComplete="new-password"
          hint="At least 8 characters."
          {...form.field('newPassword')}
        />
        <SubmitButton busy={form.submitting} busyLabel="Saving password…">
          Save new password
        </SubmitButton>
      </form>
      <p className="links">
        <Link to="/login">Back to login</Link>
      </p>
    </AuthLayout>
  );
}
