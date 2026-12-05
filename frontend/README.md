# Smart Traffic Signal Optimizer — Frontend

React and Vite-based frontend for visualizing traffic signal optimization using a Fractional Knapsack-based backend.

## Features

- Interactive four-direction traffic intersection
- Traffic density input
- Green signal timing configuration
- Optimization result visualization
- Backend REST API integration
- Error handling and input feedback

## Run Locally

```bash
npm install
```

Create a `.env` file with:

```env
VITE_API_BASE_URL=http://localhost:1000
```

Start the frontend:

```bash
npm run dev
```

The application runs at http://localhost:1001.

Ensure that the Spring Boot backend is running on port 1000.

## Deployment

The frontend is deployed using Vercel.

Configure `VITE_API_BASE_URL` with the deployed backend origin before building the application.

## Documentation

Refer to the [main project README](../README.md) for project architecture, algorithm details, and licensing information.