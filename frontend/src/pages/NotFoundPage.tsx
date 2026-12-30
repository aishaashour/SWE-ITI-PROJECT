import { Link } from 'react-router';
import { AuthLayout } from '../layout/AuthLayout';

export function NotFoundPage() {
  return (
    <AuthLayout title="Page not found" intro="The address may have changed or been mistyped.">
      <Link className="button primary" to="/">
        Go to the start page
      </Link>
    </AuthLayout>
  );
}
