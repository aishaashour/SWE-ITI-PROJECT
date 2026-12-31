import { useRef, useState, type ChangeEvent, type FormEvent } from 'react';
import { ApiError } from '../api/auth';

type Values<K extends string> = Record<K, string>;
type Errors<K extends string> = Partial<Record<K, string>>;

interface Options<K extends string> {
  initial: Values<K>;
  validate: (values: Values<K>) => Errors<K>;
  submit: (values: Values<K>) => Promise<void>;
}

/** Validates a field when it is left, clears its error on the next edit, and checks everything on submit. */
export function useForm<K extends string>({ initial, validate, submit }: Options<K>) {
  const [values, setValues] = useState(initial);
  const [errors, setErrors] = useState<Errors<K>>({});
  const [formError, setFormError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const inFlight = useRef(false);

  function showErrors(form: HTMLFormElement, next: Errors<K>) {
    setErrors(next);
    const first = (Object.keys(initial) as K[]).find((name) => next[name]);
    const element = first && form.elements.namedItem(first);
    if (element instanceof HTMLElement) element.focus();
  }

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (inFlight.current) return;
    const form = event.currentTarget;

    setFormError('');
    const invalid = validate(values);
    showErrors(form, invalid);
    if (Object.values(invalid).some(Boolean)) return;

    inFlight.current = true;
    setSubmitting(true);
    try {
      await submit(values);
    } catch (error) {
      if (!(error instanceof ApiError)) throw error;
      const known = Object.fromEntries(
        Object.entries(error.fieldErrors).filter(([name]) => name in initial),
      ) as Errors<K>;
      if (Object.keys(known).length > 0) showErrors(form, known);
      else setFormError(error.message);
    } finally {
      inFlight.current = false;
      setSubmitting(false);
    }
  }

  function field(name: K) {
    return {
      name,
      value: values[name],
      error: errors[name],
      onChange: (event: ChangeEvent<HTMLInputElement>) => {
        const { value } = event.target;
        setValues((current) => ({ ...current, [name]: value }));
        setErrors((current) => ({ ...current, [name]: undefined }));
      },
      onBlur: () => setErrors((current) => ({ ...current, [name]: validate(values)[name] })),
    };
  }

  function reset() {
    setValues(initial);
    setErrors({});
  }

  return { field, formError, submitting, onSubmit, reset };
}
