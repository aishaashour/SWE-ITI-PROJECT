import { useId, useState, type ComponentProps } from 'react';

interface FieldProps extends ComponentProps<'input'> {
  label: string;
  hint?: string;
  error?: string;
}

export function Field({ label, hint, error, type = 'text', ...input }: FieldProps) {
  const id = useId();
  const [visible, setVisible] = useState(false);
  const isPassword = type === 'password';

  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <div className="field-control">
        <input
          {...input}
          id={id}
          type={isPassword && visible ? 'text' : type}
          required
          aria-invalid={error ? true : undefined}
          aria-describedby={`${id}-message`}
        />
        {isPassword && (
          <button
            type="button"
            className="field-toggle"
            aria-label={`${visible ? 'Hide' : 'Show'} ${label.toLowerCase()}`}
            onClick={() => setVisible(!visible)}
          >
            {visible ? 'Hide' : 'Show'}
          </button>
        )}
      </div>
      {/* Always rendered, so an error never pushes the button away from the pointer. */}
      <p id={`${id}-message`} className={error ? 'field-message error' : 'field-message'} aria-live="polite">
        {error ?? hint}
      </p>
    </div>
  );
}

export function SubmitButton({ busy, children, busyLabel }: { busy: boolean; children: string; busyLabel: string }) {
  return (
    <button type="submit" className="button primary" aria-busy={busy}>
      {busy ? busyLabel : children}
    </button>
  );
}

export function FormError({ message }: { message: string }) {
  return message ? (
    <p className="notice error" role="alert">
      {message}
    </p>
  ) : null;
}
