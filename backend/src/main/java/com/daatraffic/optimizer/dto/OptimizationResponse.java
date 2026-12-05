package com.daatraffic.optimizer.dto;

import java.util.Map;

public record OptimizationResponse(
        String algorithmName,
        String designTechnique,
        double availableGreenTime,
        double minimumGreenTime,
        double maximumGreenTime,
        double serviceRateVehiclesPerSecond,
        Map<String, Double> allocations,
        Map<String, Double> estimatedVehiclesServed,
        Map<String, Double> remainingVehicles,
        double totalAllocatedTime,
        double remainingTime,
        double totalBenefit,
        Map<String, Double> ratios,
        String timeComplexity,
        String spaceComplexity
) {}
