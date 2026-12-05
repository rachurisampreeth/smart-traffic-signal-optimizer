# Smart Traffic Signal Optimizer Backend

Spring Boot API that allocates green time across North, South, East, and West according to traffic demand. This is an academic simulation and does not control real traffic signals.

## Allocation model

The frontend explicitly requests `FRACTIONAL_KNAPSACK` and sends one global `serviceRateVehiclesPerSecond` value shared by all four directions. The input defaults to `0.5` vehicles/second as an illustrative simulation assumption, not a measured national average. For older API clients omitting the field, the backend uses the same configurable fallback (`OPTIMIZER_DISCHARGE_RATE_VEHICLES_PER_SECOND`).

For submitted volume $V_i$ and allocated green time $T_i$, every direction uses the same request rate $R$: estimated vehicles served are $\min(V_i,R T_i)$ and remaining demand is $V_i-\min(V_i,R T_i)$. Congestion priority is $C_i=1+V_i/V_{max}$, with $C_i=1$ when all volumes are zero. The optional item's useful weight is $W_i=\min(g_{i,max}-m,\max(0,V_i-Rm)/R)$ seconds. Its weighted profit is $B_i=C_i\min(V_i-Rm,RW_i)$, and its weighted profit per second is $B_i/W_i=C_iR$ when $W_i>0$. These are optimization scores, not literal vehicle counts; actual served/remaining vehicle estimates continue to use the unweighted formula above. The total optional capacity is $T_r=T-4m$.

For counts $(200,150,60,40)$, $T=90$, $m=5$, maximum $40$, and $R=2$, priorities are $(2,1.75,1.3,1.2)$ and weighted ratios are $(4,3.5,2.6,2.4)$ score/second. Useful optional weights are $(35,35,25,15)$ seconds. The 70 optional seconds go to North and South in priority order, yielding allocations $(40,40,5,5)$ with no equal-time fairness split.

`minimumGreenTime` is required. `maximumGreenTime` is an optional shared per-direction cap, defaulting to `availableGreenTime` when omitted or blank for older clients. An explicit zero is a real zero-second cap (not “unlimited”); it is rejected if it is below the minimum. The request is infeasible if $T<4m$. Allocations stay within each bound and the total budget; unused time remains unused if every queue benefit has saturated or every phase has reached its cap. The project allocates green time only and does not model yellow/all-red clearance, pedestrian phases, movement conflicts, or phase sequencing.

Items are sorted by $B_i/W_i$ and allocated greedily. Equal ratios use stable North, South, East, West input order; capacity is not split to enforce fairness. The optimality guarantee applies only to these divisible, fixed-priority weighted items under the modeled queue/capacity limits, not to real-world throughput or delay.

## API

`POST /api/optimize`

Request:

```json
{
  "north": 200,
  "south": 100,
  "east": 400,
  "west": 200,
  "availableGreenTime": 90,
  "minimumGreenTime": 10,
  "maximumGreenTime": 30,
  "serviceRateVehiclesPerSecond": 0.5,
  "algorithm": "FRACTIONAL_KNAPSACK"
}
```

The response includes `algorithmName`, `designTechnique`, `availableGreenTime`, `minimumGreenTime`, `maximumGreenTime`, the echoed `serviceRateVehiclesPerSecond`, `allocations`, per-direction `estimatedVehiclesServed` and `remainingVehicles`, `totalAllocatedTime`, `remainingTime`, `totalBenefit` (congestion-weighted optimization score), `ratios` (weighted score per optional second, or zero when capped/cleared), `timeComplexity`, and `spaceComplexity`. Invalid or infeasible requests return HTTP 400 with `error` and `message` fields. Omitting `algorithm` preserves the legacy proportional mode for backward compatibility; an unknown explicit algorithm is rejected. A submitted service rate must be finite and greater than zero.

## Configuration

`PORT` sets the HTTP port (default `1000`). `CORS_ALLOWED_ORIGIN` sets the allowed frontend origin (default `http://localhost:1001`). `OPTIMIZER_DISCHARGE_RATE_VEHICLES_PER_SECOND` sets the illustrative fallback for older clients (default `0.5`); the current frontend always sends the user's one global rate. Spring reads these as process environment variables and does not load `.env` files automatically.

## Run locally

Requires Java 21 and Maven 3.9+:

```powershell
$env:PORT = "1000"
$env:CORS_ALLOWED_ORIGIN = "http://localhost:1001"
mvn clean test
mvn spring-boot:run
```

The API is available at `http://localhost:1000`. Configure the frontend's `VITE_API_BASE_URL` to the API origin. For deployment, set `PORT`, set `CORS_ALLOWED_ORIGIN` to the deployed frontend origin, and build the frontend with its deployed API URL; no credentials or secrets are required by this service.
