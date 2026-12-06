# DigiCart Frontend

The frontend lives entirely in this directory and uses JavaScript, React, Vite, Material UI, and React Router.

## Local setup

```powershell
npm install
npm run dev
```

Vite serves the frontend at `http://localhost:5173` by default.

Copy `.env.example` to `.env.local` if you need to override the local API addresses. The template contains no secrets.

## Quality commands

```powershell
npm run lint
npm test
npm run build
```

API requests are centralized in `src/api/client.js`. Browser requests include cookies and send the CSRF cookie as `X-XSRF-TOKEN` for state-changing requests. Backend authorization remains authoritative.
