import { useState } from 'react';
import { Link } from 'react-router';
import { authApi } from '../api/auth';
import { Field, FormError, SubmitButton } from '../forms/Field';
import { useForm } from '../forms/useForm';
import { checkEmail } from '../forms/validation';
import { AuthLayout } from '../layout/AuthLayout';

export function ForgotPasswordPage() {
  const [requestedFor, setRequestedFor] = useState('');

  const form = useForm({
    initial: { email: '' },
    validate: ({ email }) => ({ email: checkEmail(email) }),
    submit: async ({ email }) => {
      await authApi.forgotPassword(email.trim());
      setRequestedFor(email.trim());
    },
  });

  return (
    <AuthLayout title="Reset your password" intro="Enter your account email to get a link for choosing a new password.">
      {requestedFor ? (
        // Worded so it never confirms whether the email has an account.
        <p className="notice success" role="status">
          If {requestedFor} has an account, a reset link has been created for it. The link works once and expires in 30
          minutes.
        </p>
      ) : (
        <form onSubmit={form.onSubmit} noValidate>
          <FormError message={form.formError} />
          <Field label="Email" type="email" autoComplete="email" {...form.field('email')} />
          <SubmitButton busy={form.submitting} busyLabel="Requesting link…">
            Request reset link
          </SubmitButton>
        </form>
      )}
      <p className="links">
        <Link to="/login">Back to login</Link>
      </p>
    </AuthLayout>
  );
}
