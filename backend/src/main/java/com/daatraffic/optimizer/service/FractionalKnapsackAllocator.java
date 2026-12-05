package com.daatraffic.optimizer.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class FractionalKnapsackAllocator {
    private static final List<String> DIRECTIONS = List.of("north", "south", "east", "west");

    Result allocate(Map<String, Double> traffic, double available, double minimum,
                    double maximum, double dischargeRate) {
        Map<String, Double> allocations = new LinkedHashMap<>();
        for (String direction : DIRECTIONS) allocations.put(direction, minimum);

        double capacity = available - DIRECTIONS.size() * minimum;
        double maximumTraffic = DIRECTIONS.stream().mapToDouble(traffic::get).max().orElse(0.0);
        List<Candidate> candidates = new ArrayList<>();
        Map<String, Double> ratios = new LinkedHashMap<>();
        for (String direction : DIRECTIONS) {
            double vehicles = traffic.get(direction);
            double demandAfterMinimum = Math.max(0.0, vehicles - dischargeRate * minimum);
            double weight = Math.min(maximum - minimum, demandAfterMinimum / dischargeRate);
            double congestionPriority = maximumTraffic == 0.0 ? 1.0 : 1.0 + vehicles / maximumTraffic;
            double ratio = congestionPriority * dischargeRate;
            ratios.put(direction, ratio);
            if (weight > 0.0) candidates.add(new Candidate(direction, weight, ratio));
        }
        candidates.sort((left, right) -> Double.compare(right.ratio(), left.ratio()));

        for (Candidate candidate : candidates) {
            if (capacity <= 0.0 || candidate.ratio() <= 0.0) break;
            double grant = Math.min(candidate.weight(), capacity);
            allocations.put(candidate.direction(), allocations.get(candidate.direction()) + grant);
            capacity -= grant;
        }

        double totalBenefit = candidates.stream()
            .mapToDouble(candidate -> candidate.ratio()
                * Math.max(0.0, allocations.get(candidate.direction()) - minimum))
            .sum();
        if (!Double.isFinite(totalBenefit)) {
            throw new IllegalArgumentException("Total benefit is outside the supported numeric range.");
        }
        return new Result(allocations, ratios, totalBenefit);
    }

    private record Candidate(String direction, double weight, double ratio) {}

    record Result(Map<String, Double> allocations, Map<String, Double> ratios, double totalBenefit) {}
}
