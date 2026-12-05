package com.daatraffic.optimizer.dto;

public record OptimizeRequest(
        Object north,
        Object south,
        Object east,
        Object west,
        Object availableGreenTime,
        Object minimumGreenTime,
        Object maximumGreenTime,
        Object serviceRateVehiclesPerSecond,
        String algorithm
) {
    public OptimizeRequest(Object north, Object south, Object east, Object west,
                           Object availableGreenTime, Object minimumGreenTime) {
        this(north, south, east, west, availableGreenTime, minimumGreenTime, null, null, null);
    }

    public OptimizeRequest(Object north, Object south, Object east, Object west,
                           Object availableGreenTime, Object minimumGreenTime, String algorithm) {
        this(north, south, east, west, availableGreenTime, minimumGreenTime, null, null, algorithm);
    }

    public OptimizeRequest(Object north, Object south, Object east, Object west,
                           Object availableGreenTime, Object minimumGreenTime,
                           Object maximumGreenTime, String algorithm) {
        this(north, south, east, west, availableGreenTime, minimumGreenTime,
                maximumGreenTime, null, algorithm);
    }
}
