# 🚦 Smart Traffic Signal Optimizer

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-green)
![React](https://img.shields.io/badge/React-19-blue)
![Vite](https://img.shields.io/badge/Vite-8-purple)
![Algorithm](https://img.shields.io/badge/Algorithm-Fractional%20Knapsack-yellow)
![License](https://img.shields.io/badge/License-All%20Rights%20Reserved-red)

A full-stack traffic signal optimization application that uses the **Fractional Knapsack algorithm** to dynamically allocate green signal time based on traffic density, congestion priority, vehicle service rates and available timing constraints.

The project demonstrates the practical application of Design and Analysis of Algorithms (DAA) to an urban traffic management problem.

## 🌐 Live Deployment

**Live Application:** https://smart-traffic-signal-optimizer-fron.vercel.app/

- Frontend hosted on Vercel
- Backend hosted on Render

The backend may require additional startup time when accessed after a period of inactivity.

## 📌 Problem Statement

Traditional traffic signals often operate using fixed timing schedules without considering changing traffic densities across different directions. This can lead to unnecessary waiting times, inefficient utilization of green signal duration and increased traffic congestion.

The Smart Traffic Signal Optimizer addresses this problem through a simulated optimization model that dynamically distributes available green signal time according to traffic demand and congestion priority.

## 🎯 Project Objectives

- Allocate green signal time dynamically based on traffic demand.
- Apply the Fractional Knapsack algorithm to traffic resource allocation.
- Prioritize congested traffic directions.
- Respect minimum and maximum green-time constraints.
- Estimate the number of vehicles served and remaining traffic.
- Demonstrate the integration of algorithm design with full-stack development.

## ✨ Key Features

- Interactive four-direction traffic intersection visualization.
- Dynamic traffic density inputs.
- Fractional Knapsack-based optimization.
- Configurable total available green time.
- Minimum and maximum green-time constraints.
- Adjustable vehicle service rate.
- Congestion-weighted traffic prioritization.
- Estimated vehicles served and remaining vehicles.
- Optimization result visualization.
- REST API integration.
- Input validation and error handling.
- Responsive web interface.

## 🛠️ Technology Stack

| Layer | Technologies |
| --- | --- |
| Frontend | React, JavaScript, Vite |
| Styling | Tailwind CSS, CSS |
| Icons | Lucide React |
| Backend | Java 21, Spring Boot 3.5.6 |
| API | REST API, JSON |
| Algorithm | Fractional Knapsack |
| Design Technique | Greedy Method |
| Build Tools | Maven, npm |
| Testing | Spring Boot Test, JUnit |
| Containerization | Docker |
| Frontend Deployment | Vercel |
| Backend Deployment | Render |
| Version Control | Git, GitHub |

## 🧠 Algorithm: Fractional Knapsack

Fractional Knapsack is a greedy optimization algorithm that maximizes the total benefit obtained under a limited resource capacity by allowing fractional allocation of items.

In this project, the limited resource is the available green signal time.

### Algorithm Mapping

| Fractional Knapsack Concept | Traffic Optimization Concept |
| --- | --- |
| Knapsack capacity | Available green signal time |
| Items | North, South, East and West traffic directions |
| Item weight | Useful green signal duration |
| Item profit | Congestion-weighted traffic service benefit |
| Profit-to-weight ratio | Weighted benefit per second |
| Fractional selection | Partial allocation of green signal time |

### Working Principle

1. Collect traffic counts for all four directions.
2. Validate the available green time and timing constraints.
3. Assign the required minimum green time to each direction.
4. Calculate the congestion priority and useful additional green time.
5. Calculate the weighted benefit-to-time ratio for each direction.
6. Sort the directions in descending order of their ratios.
7. Allocate the remaining green time according to priority.
8. Respect the maximum green-time constraints and remaining traffic demand.
9. Calculate estimated vehicles served and remaining vehicles.
10. Display the optimized green signal timings.

### Complexity Analysis

| Complexity | Value |
| --- | --- |
| Time Complexity | O(n log n) |
| Space Complexity | O(n) |

Here, n represents the number of traffic directions.

The optimization guarantee applies to the modeled Fractional Knapsack objective and its assumptions, rather than real-world traffic throughput.

## 🏗️ System Architecture

```text
                  User
                    |
                    v
          React + Vite Frontend
                (Vercel)
                    |
                    v
               REST API
                    |
                    v
          Spring Boot Backend
                (Render)
                    |
                    v
             Input Validation
                    |
                    v
       Fractional Knapsack Allocator
                    |
                    v
        Optimized Traffic Timings
                    |
                    v
          Result Visualization
```

## 📂 Repository Structure

```text
smart-traffic-signal-optimizer/
|
|-- backend/
|   |-- src/
|   |   |-- main/
|   |   |   |-- java/
|   |   |   |-- resources/
|   |   |-- test/
|   |-- Dockerfile
|   |-- pom.xml
|   |-- .env.example
|   |-- README.md
|
|-- frontend/
|   |-- public/
|   |-- src/
|   |   |-- assets/
|   |   |-- components/
|   |   |-- data/
|   |   |-- hooks/
|   |   |-- pages/
|   |   |-- services/
|   |-- package.json
|   |-- package-lock.json
|   |-- vite.config.js
|   |-- .env.example
|   |-- .env.production.example
|   |-- README.md
|
|-- .gitignore
|-- LICENSE
|-- README.md
```

## 🚀 Local Installation and Setup

### Prerequisites

Ensure that the following tools are installed:

- Java Development Kit (JDK) 21
- Apache Maven 3.9 or later
- Node.js 22.12 or later (a supported LTS version is recommended)
- npm
- Git

Verify the installations:

```bash
java -version
mvn -version
node -v
npm -v
git --version
```

### Step 1: Clone the Repository

```bash
git clone https://github.com/rachurisampreeth/smart-traffic-signal-optimizer.git
cd smart-traffic-signal-optimizer
```

### Step 2: Start the Backend

Navigate to the backend directory:

```bash
cd backend
```

Install dependencies and build the application:

```bash
mvn clean install
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

The backend will run at:

```text
http://localhost:1000
```

Keep this terminal running.

### Step 3: Configure the Frontend

Open a new terminal and navigate to the frontend directory from the project root:

```bash
cd frontend
```

Install the dependencies:

```bash
npm ci
```

Create a file named `.env` inside the frontend directory.

Add the following environment variable:

```env
VITE_API_BASE_URL=http://localhost:1000
```

Windows CMD users can create this file directly using:

```cmd
echo VITE_API_BASE_URL=http://localhost:1000> .env
```

### Step 4: Start the Frontend

```bash
npm run dev
```

The frontend will run at:

```text
http://localhost:1001
```

Open this URL in your browser to access the application.

### Local Service Configuration

| Service | Port | URL |
| --- | --- | --- |
| Frontend | 1001 | http://localhost:1001 |
| Backend | 1000 | http://localhost:1000 |

Both services must be running for local optimization functionality.

## 🔌 REST API Documentation

### Optimize Traffic Signal Timings

```http
POST /api/optimize
Content-Type: application/json
```

### Example Request

```json
{
  "north": 200,
  "south": 150,
  "east": 60,
  "west": 40,
  "availableGreenTime": 90,
  "minimumGreenTime": 5,
  "maximumGreenTime": 40,
  "serviceRateVehiclesPerSecond": 2,
  "algorithm": "FRACTIONAL_KNAPSACK"
}
```

### Expected Green-Time Allocation

| Direction | Green Time |
| --- | --- |
| North | 40 seconds |
| South | 40 seconds |
| East | 5 seconds |
| West | 5 seconds |
| Total | 90 seconds |

The API returns information including:

- Algorithm name and design technique.
- Direction-wise green-time allocations.
- Estimated vehicles served.
- Remaining traffic.
- Total allocated time.
- Remaining available time.
- Congestion-weighted optimization score.
- Algorithm complexity.

Invalid or infeasible requests return an appropriate HTTP 400 error response.

## ⚙️ Environment Variables

### Backend

| Variable | Default Value | Purpose |
| --- | --- | --- |
| PORT | 1000 | Backend server port |
| CORS_ALLOWED_ORIGIN | http://localhost:1001 | Allowed frontend origin |
| OPTIMIZER_DISCHARGE_RATE_VEHICLES_PER_SECOND | 0.5 | Default illustrative vehicle service rate |

Spring Boot reads these values as process environment variables.

### Frontend

| Variable | Local Value |
| --- | --- |
| VITE_API_BASE_URL | http://localhost:1000 |

No API keys or database credentials are required for the documented local configuration.

## ☁️ Cloud Deployment

### Backend — Render

The Spring Boot backend supports Docker-based deployment.

For a new Render deployment from this combined repository:

- Root directory: `backend`
- Runtime: Docker
- Dockerfile: `backend/Dockerfile` relative to the repository root
- Environment variable `CORS_ALLOWED_ORIGIN`: deployed frontend URL

The backend uses the port provided by its environment.

### Frontend — Vercel

For a new Vercel deployment from this combined repository:

- Framework preset: Vite
- Root directory: `frontend`
- Install command: `npm ci`
- Build command: `npm run build`
- Output directory: `dist`

Configure the following environment variable with the actual deployed backend origin:

```env
VITE_API_BASE_URL=https://your-backend.onrender.com
```

Replace the placeholder with the actual Render service URL.

### Existing Live Application

https://smart-traffic-signal-optimizer-fron.vercel.app/

## 🧪 Testing

### Backend Tests

From the backend directory:

```bash
mvn clean test
```

The backend includes tests for optimization logic, request validation and API integration.

### Frontend Production Build

From the frontend directory:

```bash
npm run build
```

Preview the production build:

```bash
npm run preview
```

## 📈 Future Enhancements

- Real-time traffic density detection.
- Computer vision-based vehicle counting.
- Emergency vehicle prioritization.
- Multi-intersection traffic coordination.
- Historical traffic analysis.
- Traffic prediction using machine learning.
- Integration with IoT-based traffic monitoring systems.
- Advanced traffic simulation and performance evaluation.

## 🎓 Learning Outcomes

This project demonstrates practical knowledge of:

- Design and Analysis of Algorithms.
- Fractional Knapsack and greedy optimization.
- Java and Spring Boot development.
- React-based frontend development.
- REST API design and integration.
- Constraint-based resource allocation.
- Software testing and validation.
- Git and GitHub version control.
- Docker containerization.
- Cloud application deployment.
- Full-stack application development.

## ⚠️ Disclaimer

This application is an academic traffic optimization simulation.

It does not directly control real-world traffic signals and does not model all traffic safety requirements, such as pedestrian phases, yellow signal intervals, all-red clearance intervals or conflicting traffic movements.

The vehicle service rates and optimization results are based on illustrative simulation assumptions.

## 👨‍💻 Author

**Sampreeth Rachuri**

GitHub: https://github.com/rachurisampreeth

## 🔒 Copyright and License

Copyright © 2026 Sampreeth Rachuri. All Rights Reserved.

This repository is publicly available for portfolio demonstration, inspection and evaluation.

Unauthorized reproduction, redistribution, modification, commercial exploitation or submission of this project as one's own work is prohibited, except as permitted by applicable law or GitHub's Terms of Service.

Third-party dependencies remain subject to their respective licenses.

For usage permissions, contact the copyright owner through GitHub.

See the [LICENSE](LICENSE) file for the complete copyright and usage terms.