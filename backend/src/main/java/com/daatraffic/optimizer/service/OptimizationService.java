package com.daatraffic.optimizer.service;

import com.daatraffic.optimizer.dto.OptimizationResponse;
import com.daatraffic.optimizer.dto.OptimizeRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OptimizationService {
    private static final List<String> DIRECTIONS = List.of("north", "south", "east", "west");
    private static final String AVAILABLE_GREEN_TIME = "availableGreenTime";
    private static final String MINIMUM_GREEN_TIME = "minimumGreenTime";
    private static final String MAXIMUM_GREEN_TIME = "maximumGreenTime";
    private static final String SERVICE_RATE = "serviceRateVehiclesPerSecond";
    @Value("${optimizer.discharge-rate-vehicles-per-second:0.5}")
    private double dischargeRateVehiclesPerSecond = 0.5;
    private final FractionalKnapsackAllocator fractionalKnapsackAllocator = new FractionalKnapsackAllocator();

    public OptimizationResponse optimize(OptimizeRequest request) {
        Map<String, Double> input = validatedInput(request);
        double available = input.get(AVAILABLE_GREEN_TIME);
        double minimum = input.get(MINIMUM_GREEN_TIME);
        double maximum = input.get(MAXIMUM_GREEN_TIME);
        Algorithm algorithm = Algorithm.parse(request.algorithm());
        double serviceRate = serviceRateFor(request);
        double totalTraffic = DIRECTIONS.stream().mapToDouble(input::get).sum();
        if (!Double.isFinite(totalTraffic)) throw new IllegalArgumentException("Total traffic must be a finite number.");
        AllocationResult allocation = allocate(input, available, minimum, maximum, totalTraffic, serviceRate, algorithm);
        double totalAllocatedTime = DIRECTIONS.stream().mapToDouble(allocation.allocations()::get).sum();
        EstimatedDemand demand = estimateDemand(input, allocation.allocations(), serviceRate);

        return new OptimizationResponse(
                algorithm.displayName,
                algorithm.designTechnique,
                available,
                minimum,
                maximum,
                serviceRate,
                allocation.allocations(),
                demand.served(),
                demand.remaining(),
                totalAllocatedTime,
                Math.max(0.0, available - totalAllocatedTime),
                allocation.totalBenefit(),
                allocation.ratios(),
                algorithm == Algorithm.FRACTIONAL_KNAPSACK ? "O(n log n)" : "O(n)",
                "O(n)"
        );
    }

    private double serviceRateFor(OptimizeRequest request) {
        Object submitted = request.serviceRateVehiclesPerSecond();
        double serviceRate = submitted == null || "".equals(submitted)
                ? dischargeRateVehiclesPerSecond
                : parseNumber(SERVICE_RATE, submitted);
        if (submitted != null && !"".equals(submitted) && serviceRate <= 0.0) {
            throw new IllegalArgumentException("Vehicle service rate must be greater than zero.");
        }
        if (!Double.isFinite(serviceRate) || serviceRate <= 0.0) {
            throw new IllegalStateException("Configured default service rate must be a finite value greater than zero.");
        }
        return serviceRate;
    }

    private AllocationResult allocate(Map<String, Double> input, double available, double minimum, double maximum,
                                       double totalTraffic, double serviceRate, Algorithm algorithm) {
        if (algorithm == Algorithm.FRACTIONAL_KNAPSACK) {
            FractionalKnapsackAllocator.Result result = fractionalKnapsackAllocator.allocate(
                    input, available, minimum, maximum, serviceRate);
            return new AllocationResult(result.allocations(), result.ratios(), result.totalBenefit());
        }
        Map<String, Double> trafficRatios = new LinkedHashMap<>();
        for (String direction : DIRECTIONS) {
            trafficRatios.put(direction, totalTraffic == 0.0 ? 0.0 : input.get(direction) / totalTraffic);
        }
        Map<String, Double> allocations = calculateAllocations(input, available, minimum, totalTraffic, trafficRatios);
        return new AllocationResult(allocations, trafficRatios, calculateTotalBenefit(input, allocations));
    }

    private EstimatedDemand estimateDemand(Map<String, Double> input, Map<String, Double> allocations,
                                           double serviceRate) {
        Map<String, Double> served = new LinkedHashMap<>();
        Map<String, Double> remaining = new LinkedHashMap<>();
        for (String direction : DIRECTIONS) {
            double estimated = Math.min(input.get(direction), serviceRate * allocations.get(direction));
            served.put(direction, estimated);
            remaining.put(direction, input.get(direction) - estimated);
        }
        return new EstimatedDemand(served, remaining);
    }

    private record AllocationResult(Map<String, Double> allocations, Map<String, Double> ratios, double totalBenefit) {}

    private record EstimatedDemand(Map<String, Double> served, Map<String, Double> remaining) {}

    private double calculateTotalBenefit(Map<String, Double> traffic, Map<String, Double> allocations) {
        double benefit = DIRECTIONS.stream()
                .mapToDouble(direction -> traffic.get(direction) * allocations.get(direction))
                .sum();
        if (!Double.isFinite(benefit)) {
            throw new IllegalArgumentException("Total benefit is outside the supported numeric range.");
        }
        return benefit;
    }

    private Map<String, Double> calculateAllocations(Map<String, Double> traffic, double available,
                                                      double minimum, double totalTraffic,
                                                      Map<String, Double> ratios) {
        if (totalTraffic == 0.0) {
            return equalAllocations(available, DIRECTIONS);
        }

        Map<String, Double> proportional = new LinkedHashMap<>();
        for (String direction : DIRECTIONS) {
            proportional.put(direction, available * ratios.get(direction));
        }
        if (proportional.values().stream().allMatch(share -> share >= minimum)) return proportional;
        return enforceMinimum(traffic, available, minimum);
    }

    private Map<String, Double> enforceMinimum(Map<String, Double> traffic, double available, double minimum) {
        Map<String, Double> allocations = new LinkedHashMap<>();
        List<String> unfixed = new java.util.ArrayList<>(DIRECTIONS);
        double remaining = available;
        while (!unfixed.isEmpty()) {
            remaining = allocateActiveDirections(traffic, allocations, unfixed, remaining, minimum);
        }
        return allocations;
    }

    private double allocateActiveDirections(Map<String, Double> traffic, Map<String, Double> allocations,
                                            List<String> unfixed, double remaining, double minimum) {
        double unfixedTraffic = unfixed.stream().mapToDouble(traffic::get).sum();
        if (unfixedTraffic == 0.0) {
            allocations.putAll(equalAllocations(remaining, unfixed));
            unfixed.clear();
            return remaining;
        }

        List<String> belowMinimum = belowMinimum(traffic, unfixed, remaining, unfixedTraffic, minimum);
        if (belowMinimum.isEmpty()) {
            for (String direction : unfixed) {
                allocations.put(direction, remaining * (traffic.get(direction) / unfixedTraffic));
            }
            unfixed.clear();
            return remaining;
        }

        for (String direction : belowMinimum) allocations.put(direction, minimum);
        unfixed.removeAll(belowMinimum);
        return remaining - minimum * belowMinimum.size();
    }

    private List<String> belowMinimum(Map<String, Double> traffic, List<String> directions,
                                      double available, double totalTraffic, double minimum) {
        return directions.stream()
                .filter(direction -> available * (traffic.get(direction) / totalTraffic) < minimum)
                .toList();
    }

    private Map<String, Double> equalAllocations(double available, List<String> directions) {
        Map<String, Double> allocations = new LinkedHashMap<>();
        double share = available / directions.size();
        for (String direction : directions) allocations.put(direction, share);
        return allocations;
    }

    private Map<String, Double> validatedInput(OptimizeRequest request) {
        Map<String, Object> raw = new LinkedHashMap<>();
        raw.put("north", request.north());
        raw.put("south", request.south());
        raw.put("east", request.east());
        raw.put("west", request.west());
        raw.put(AVAILABLE_GREEN_TIME, request.availableGreenTime());
        raw.put(MINIMUM_GREEN_TIME, request.minimumGreenTime());

        Map<String, Double> values = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : raw.entrySet()) {
            values.put(entry.getKey(), parseNumber(entry.getKey(), entry.getValue()));
        }
        for (String direction : DIRECTIONS) {
            if (values.get(direction) < 0.0) throw new IllegalArgumentException("Traffic values must be non-negative.");
        }
        double available = values.get(AVAILABLE_GREEN_TIME);
        double minimum = values.get(MINIMUM_GREEN_TIME);
        Object requestedMaximum = request.maximumGreenTime();
        double maximum = requestedMaximum == null || "".equals(requestedMaximum)
            ? available
            : parseNumber(MAXIMUM_GREEN_TIME, requestedMaximum);
        values.put(MAXIMUM_GREEN_TIME, maximum);
        if (available <= 0.0) throw new IllegalArgumentException("Available green time must be greater than zero.");
        if (minimum < 0.0) throw new IllegalArgumentException("Minimum green time cannot be negative.");
        if (maximum < minimum) throw new IllegalArgumentException("Maximum green time cannot be less than minimum green time.");
        if (maximum > available) throw new IllegalArgumentException("Maximum green time cannot exceed available green time.");
        if (available < DIRECTIONS.size() * minimum) {
            throw new IllegalArgumentException("Available green time must be at least four times the minimum green time.");
        }
        return values;
    }

    private double parseNumber(String name, Object raw) {
        if (raw == null || "".equals(raw)) throw requiredNumber(name);
        double value;
        try {
                value = raw instanceof Number number
                    ? number.doubleValue()
                    : Double.parseDouble((String) raw);
        } catch (ClassCastException | NumberFormatException exception) {
            throw requiredNumber(name);
        }
        if (!Double.isFinite(value)) throw requiredNumber(name);
        return value;
    }

    private IllegalArgumentException requiredNumber(String name) {
        return new IllegalArgumentException(name + " is required and must be a number.");
    }

    private enum Algorithm {
        FRACTIONAL_KNAPSACK("Fractional Knapsack", "Queue-Saturated Bounded Fractional Knapsack"),
        PROPORTIONAL_ALLOCATION("Proportional Allocation", "Traffic Proportion");

        private final String displayName;
        private final String designTechnique;

        Algorithm(String displayName, String designTechnique) {
            this.displayName = displayName;
            this.designTechnique = designTechnique;
        }

        private static Algorithm parse(String requested) {
            if (requested == null || requested.isBlank()) return PROPORTIONAL_ALLOCATION;
            String normalized = requested.replaceAll("[\\s_-]", "").toUpperCase(java.util.Locale.ROOT);
            return switch (normalized) {
                case "FRACTIONALKNAPSACK", "KNAPSACK" -> FRACTIONAL_KNAPSACK;
                case "PROPORTIONALALLOCATION", "PROPORTIONAL" -> PROPORTIONAL_ALLOCATION;
                default -> throw new IllegalArgumentException("algorithm must be FRACTIONAL_KNAPSACK or PROPORTIONAL_ALLOCATION.");
            };
        }
    }
}
