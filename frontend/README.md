# Gym front end

React + TypeScript + Vite. Covers the authentication epic (GYM-14):

| Story | Pages |
| :--- | :--- |
| GYM-19 Register an account with a role | `/register` |
| GYM-20 Log in, log out, role-based access | `/login`, `/admin`, `/coach`, `/client` |
| GYM-21 Change and reset password | `/account/password`, `/forgot-password`, `/reset-password?token=…` |

## Run

Needs Node 22.12 or newer, and the backend on port 8080 (see the root README).

```bash
cd frontend
npm ci
npm run dev
```

Open http://localhost:5173. With the backend's `dev` profile you can log in as `admin@gym.local`, `coach@gym.local` or `client@gym.local`; the password is in `backend/src/main/resources/db/seed/R__dev_seed.sql`.

Vite forwards `/api` to `http://localhost:8080`. To use another backend address, set `API_PROXY_TARGET`.

```bash
npm test         # unit and page tests
npm run build    # type check and production build
```

## Password reset links

The backend does not send emails yet: it writes the link to its log (`PASSWORD_RESET_LINK`). By default that link points to port 8080. When you run the backend locally, add this to the root `.env` so it opens the front end:

```
APP_PASSWORD_RESET_BASE_URL=http://localhost:5173/reset-password
```

`compose.yaml` does not pass this variable to the backend container, so with Docker replace `8080` with `5173` in the logged link.

## Adding a page for a role

Put its route in `src/App.tsx` inside the matching `<RequireRole>`. This only controls what is shown; the backend must check the role on every endpoint.
