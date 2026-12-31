import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { ApiError, authApi, type Role } from '../api/auth';
import { Field, FormError, SubmitButton } from '../forms/Field';
import { useForm } from '../forms/useForm';
import { checkEmail, checkFullName, checkNewPassword, checkPhone } from '../forms/validation';
import { AuthLayout } from '../layout/AuthLayout';

const ROLES: { value: Role; label: string; description: string }[] = [
  { value: 'CLIENT', label: 'Client', description: 'Join a gym and book classes' },
  { value: 'COACH', label: 'Coach', description: 'Run classes and record attendance' },
  { value: 'ADMIN', label: 'Administrator', description: 'Manage a gym and its members' },
];

export function RegisterPage() {
  const navigate = useNavigate();
  const [role, setRole] = useState<Role>('CLIENT');

  const form = useForm({
    initial: { fullName: '', email: '', phone: '', password: '' },
    validate: (values) => ({
      fullName: checkFullName(values.fullName),
      email: checkEmail(values.email),
      phone: checkPhone(values.phone),
      password: checkNewPassword(values.password),
    }),
    submit: async ({ fullName, email, phone, password }) => {
      try {
        const user = await authApi.register({
          fullName: fullName.trim(),
          email: email.trim(),
          phone: phone.trim(),
          password,
          role,
        });
        navigate('/login', { state: { email: user.email, notice: 'Your account is ready. Log in to start.' } });
      } catch (error) {
        if (error instanceof ApiError && error.status === 409) {
          throw new ApiError(409, error.message, {
            email: 'This email already has an account. Log in instead, or use another email.',
          });
        }
        throw error;
      }
    },
  });

  return (
    <AuthLayout title="Create an account" intro="All fields are required.">
      <form onSubmit={form.onSubmit} noValidate>
        <FormError message={form.formError} />
        <fieldset className="roles">
          <legend>I am a</legend>
          {ROLES.map((option) => (
            <label key={option.value} className="role">
              <input
                type="radio"
                name="role"
                value={option.value}
                checked={role === option.value}
                onChange={() => setRole(option.value)}
              />
              <span>
                <strong>{option.label}</strong>
                <small>{option.description}</small>
              </span>
            </label>
          ))}
        </fieldset>
        <Field label="Full name" autoComplete="name" {...form.field('fullName')} />
        <Field label="Email" type="email" autoComplete="email" {...form.field('email')} />
        <Field label="Phone" type="tel" autoComplete="tel" {...form.field('phone')} />
        <Field
          label="Password"
          type="password"
          autoComplete="new-password"
          hint="At least 8 characters."
          {...form.field('password')}
        />
        <SubmitButton busy={form.submitting} busyLabel="Creating account…">
          Create account
        </SubmitButton>
      </form>
      <p className="links">
        <Link to="/login">Back to login</Link>
      </p>
    </AuthLayout>
  );
}
