import { useState } from 'react';
import { ApiError, authApi } from '../api/auth';
import { useAuth } from '../auth/AuthContext';
import { Field, FormError, SubmitButton } from '../forms/Field';
import { useForm } from '../forms/useForm';
import { checkCurrentPassword, checkNewPassword } from '../forms/validation';

export function ChangePasswordPage() {
  const { session, expire } = useAuth();
  const [changed, setChanged] = useState(false);

  const form = useForm({
    initial: { currentPassword: '', newPassword: '' },
    validate: ({ currentPassword, newPassword }) => ({
      currentPassword: checkCurrentPassword(currentPassword),
      newPassword:
        checkNewPassword(newPassword) ??
        (newPassword === currentPassword ? 'Choose a password different from the current one.' : undefined),
    }),
    submit: async ({ currentPassword, newPassword }) => {
      setChanged(false);
      try {
        await authApi.changePassword(session!.token, currentPassword, newPassword);
      } catch (error) {
        if (error instanceof ApiError && error.status === 401) return expire();
        if (error instanceof ApiError && error.status === 400 && Object.keys(error.fieldErrors).length === 0) {
          throw new ApiError(400, error.message, {
            currentPassword: "This doesn't match your current password. Check it and try again.",
          });
        }
        throw error;
      }
      form.reset();
      setChanged(true);
    },
  });

  return (
    <section className="narrow">
      <title>Change password · Gym Management</title>
      <h1>Change password</h1>
      {changed && (
        <p className="notice success" role="status">
          Your password is changed. Use the new one next time you log in.
        </p>
      )}
      <form onSubmit={form.onSubmit} noValidate>
        <FormError message={form.formError} />
        <Field
          label="Current password"
          type="password"
          autoComplete="current-password"
          {...form.field('currentPassword')}
        />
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
    </section>
  );
}
