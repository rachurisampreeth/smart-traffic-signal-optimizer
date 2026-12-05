\# Smart Traffic Signal Optimizer



A full-stack traffic signal optimization system using the \*\*Fractional Knapsack algorithm\*\* to dynamically allocate green signal time based on traffic density, congestion priority, and available timing constraints.



\## Live Demo



https://smart-traffic-signal-optimizer-fron.vercel.app/



\## Problem Statement



Traditional traffic signals operate using fixed timing schedules that may not adapt effectively to varying traffic densities. This can result in unnecessary waiting times, inefficient traffic flow, and increased congestion.



This project demonstrates an algorithm-driven approach to allocating green signal time according to traffic demand and available resources.



\## Key Features



\- Dynamic green signal time allocation

\- Fractional Knapsack-based optimization

\- Four-direction traffic intersection simulation

\- Configurable minimum and maximum green time

\- Adjustable vehicle service rate

\- Congestion-based traffic prioritization

\- Estimated vehicles served and remaining traffic

\- Interactive traffic visualization

\- REST API integration

\- Input validation and error handling

\- Responsive user interface



\## Technology Stack



\### Frontend

\- React

\- Vite

\- Tailwind CSS

\- JavaScript

\- Lucide React

\- Vercel



\### Backend

\- Java 21

\- Spring Boot 3.5.6

\- Maven

\- REST API

\- Docker

\- Render



\## Algorithm



The project applies a bounded Fractional Knapsack model using the Greedy design technique.



\- Capacity: Available green signal time

\- Items: Traffic demands from different directions

\- Weight: Useful green signal duration

\- Profit: Congestion-weighted traffic service benefit

\- Selection criteria: Profit-to-weight ratio



The algorithm prioritizes traffic directions according to their weighted benefit per second while respecting the available time budget and minimum and maximum green-time constraints.



\### Complexity



\- Time Complexity: O(n log n)

\- Space Complexity: O(n)



Here, n represents the number of traffic directions.



\## System Architecture



```text

User

&#x20; |

React Frontend (Vercel)

&#x20; |

REST API

&#x20; |

Spring Boot Backend (Render)

&#x20; |

Fractional Knapsack Optimizer

&#x20; |

Optimized Traffic Signal Timings

```



\## Repository Structure



```text

smart-traffic-signal-optimizer/

├── backend/

├── frontend/

├── .gitignore

├── LICENSE

└── README.md

```



\## Getting Started



\### Prerequisites



\- Java 21

\- Maven 3.9+

\- Node.js

\- npm



\### Run the Backend



```bash

cd backend

mvn clean install

mvn spring-boot:run

```



Backend: http://localhost:1000



\### Run the Frontend



Open a separate terminal:



```bash

cd frontend

npm install

```



Create a `.env` file using `.env.example` as a reference and configure:



```env

VITE\_API\_BASE\_URL=http://localhost:1000

```



Start the application:



```bash

npm run dev

```



Frontend: http://localhost:1001



\## API Endpoint



| Method | Endpoint | Description |

| --- | --- | --- |

| POST | /api/optimize | Calculate optimized traffic signal timings |



\## Future Enhancements



\- Real-time traffic density detection

\- Emergency vehicle prioritization

\- Multi-intersection coordination

\- Historical traffic analysis

\- Integration with traffic monitoring systems



\## Disclaimer



This project is an academic simulation demonstrating algorithm-based traffic signal optimization. It is not intended to directly control real-world traffic infrastructure.



\## Author



Sampreeth Rachuri



GitHub: https://github.com/rachurisampreeth



\## License



Copyright (c) 2026 Sampreeth Rachuri. All Rights Reserved.



This repository is publicly available for portfolio demonstration and evaluation. Unauthorized reuse, redistribution, or modification beyond applicable legal and platform permissions is prohibited.



See the \[LICENSE](LICENSE) file for complete terms.

