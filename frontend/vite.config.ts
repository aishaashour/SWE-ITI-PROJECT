import react from '@vitejs/plugin-react';
import { loadEnv } from 'vite';
import { defineConfig } from 'vitest/config';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, '.', 'API_');
  return {
    plugins: [react()],
    server: {
      port: 5173,
      strictPort: true,
      // The backend has no CORS rules, so the browser talks to Vite and Vite forwards /api.
      proxy: { '/api': env.API_PROXY_TARGET ?? 'http://localhost:8080' },
    },
    test: {
      environment: 'jsdom',
      setupFiles: './src/test/setup.ts',
      restoreMocks: true,
    },
  };
});
