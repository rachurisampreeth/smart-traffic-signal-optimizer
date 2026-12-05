# Smart Traffic Signal Optimizer

React + Vite frontend for allocating traffic-signal green time. The Spring Boot backend is authoritative for allocations and validation; this client submits traffic counts and displays the response.

## Allocation model

The backend uses constrained proportional allocation, not classical Fractional Knapsack. For each direction, it first computes `availableGreenTime × directionTraffic / totalTraffic`. If every share meets `minimumGreenTime`, those shares are returned unchanged. Otherwise, below-minimum directions are fixed at the minimum and the remaining time is redistributed proportionally among unfixed directions, repeating until all minimums are met. If all traffic is zero, available time is divided equally among directions. The proportional active-set rule does not select independent divisible items by value-to-weight ratio, so the project does not claim to implement standard Fractional Knapsack.

## Run locally

Requires Node.js and npm. From this directory:

```sh
npm install
npm run dev
```

Vite runs on `http://localhost:1001`. The local `.env` sets `VITE_API_BASE_URL=http://localhost:1000`; the API request is sent to `POST /api/optimize`.

Start the Spring Boot backend from `../../traffic-signal-optimizer-backend/traffic-signal-optimizer` using its documented Maven command. The backend allows the local frontend origin by default.

## API configuration

Set `VITE_API_BASE_URL` to the backend origin, without `/api/optimize`, before building. Vite embeds this value at build time. For same-origin hosting, leave it unset and requests use the current origin. `.env.example` documents local configuration; `.env.production.example` is a deployment example. Configure the backend's `CORS_ALLOWED_ORIGIN` to the deployed frontend origin.
