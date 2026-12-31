import { Route, Routes } from 'react-router';
import { GuestOnly, HomeRedirect, RequireAuth, RequireRole } from './auth/guards';
import { ROLE_HOME } from './auth/roles';
import { AppLayout } from './layout/AppLayout';
import { ChangePasswordPage } from './pages/ChangePasswordPage';
import { DashboardPage } from './pages/DashboardPage';
import { ForgotPasswordPage } from './pages/ForgotPasswordPage';
import { LoginPage } from './pages/LoginPage';
import { NotFoundPage } from './pages/NotFoundPage';
import { RegisterPage } from './pages/RegisterPage';
import { ResetPasswordPage } from './pages/ResetPasswordPage';

export function App() {
  return (
    <Routes>
      <Route index element={<HomeRedirect />} />

      <Route element={<GuestOnly />}>
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
      </Route>
      <Route path="forgot-password" element={<ForgotPasswordPage />} />
      <Route path="reset-password" element={<ResetPasswordPage />} />

      <Route element={<RequireAuth />}>
        <Route element={<AppLayout />}>
          <Route path="account/password" element={<ChangePasswordPage />} />
          <Route element={<RequireRole role="ADMIN" />}>
            <Route path={ROLE_HOME.ADMIN} element={<DashboardPage />} />
          </Route>
          <Route element={<RequireRole role="COACH" />}>
            <Route path={ROLE_HOME.COACH} element={<DashboardPage />} />
          </Route>
          <Route element={<RequireRole role="CLIENT" />}>
            <Route path={ROLE_HOME.CLIENT} element={<DashboardPage />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
