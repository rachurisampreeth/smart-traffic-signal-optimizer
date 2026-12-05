package com.daatraffic.optimizer.service;

import com.daatraffic.optimizer.dto.OptimizeRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationServiceTest {
    private final OptimizationService service = new OptimizationService();

    @Test
    void distributesEqualTrafficProportionally() {
        var response = service.optimize(new OptimizeRequest(100, 100, 100, 100, 60, 0));

        assertAllocations(response, 15, 15, 15, 15);
        assertEquals(0.25, response.ratios().get("north"), 1e-7);
        assertEquals(6000.0, response.totalBenefit(), 1e-7);
    }

    @Test
    void distributesUnequalTrafficProportionally() {
        var response = service.optimize(new OptimizeRequest(200, 0, 100, 100, 60, 0));

        assertAllocations(response, 30, 0, 15, 15);
        assertEquals(0.50, response.ratios().get("north"), 1e-7);
        assertEquals(0.25, response.ratios().get("east"), 1e-7);
    }

    @Test
    void pureProportionalAllocationIsUnchangedWhenItMeetsMinimum() {
        var response = service.optimize(new OptimizeRequest(200, 100, 400, 200, 90, 10));

        assertAllocations(response, 20, 10, 40, 20);
    }

    @Test
    void redistributesProportionallyWhenMinimumIsViolated() {
        var response = service.optimize(new OptimizeRequest(200, 0, 100, 100, 60, 5));

        assertAllocations(response, 27.5, 5, 13.75, 13.75);
    }

    @Test
    void fixesZeroTrafficDirectionsAtMinimumInLegacyMode() {
        var response = service.optimize(new OptimizeRequest(900, 0, 0, 0, 90, 10));

        assertAllocations(response, 60, 10, 10, 10);
    }

    @Test
    void repeatsMinimumCheckInLegacyMode() {
        var response = service.optimize(new OptimizeRequest(80, 10, 5, 5, 100, 10));

        assertAllocations(response, 70, 10, 10, 10);
    }

    @Test
    void distributesZeroTrafficEquallyInLegacyMode() {
        var response = service.optimize(new OptimizeRequest(0, 0, 0, 0, 60, 5));

        assertAllocations(response, 15, 15, 15, 15);
        assertEquals(0.0, response.totalBenefit(), 1e-7);
    }

    @Test
    void supportsFractionalProportionalAllocations() {
        var response = service.optimize(new OptimizeRequest(100, 50, 25, 25, 60, 0));

        assertAllocations(response, 30, 15, 7.5, 7.5);
    }

    @Test
    void congestionPriorityGreedilyPrefersLargerQueues() {
        var response = service.optimize(new OptimizeRequest(100, 200, 300, 400, 100, 10, 100, 2.0, "FRACTIONAL_KNAPSACK"));

        assertEquals("Fractional Knapsack", response.algorithmName());
        assertEquals(100.0, response.maximumGreenTime(), 1e-9);
        assertEquals(2.0, response.serviceRateVehiclesPerSecond(), 1e-9);
        assertAllocations(response, 10, 10, 10, 70);
        assertEquals(2.5, response.ratios().get("north"), 1e-9);
        assertEquals(4.0, response.ratios().get("west"), 1e-9);
        assertEquals(240.0, response.totalBenefit(), 1e-9);
        assertWithinBounds(response);
    }

    @Test
    void specifiedCongestionPriorityCaseAllocatesOnlyToNorthAndSouth() {
        var response = service.optimize(new OptimizeRequest(200, 150, 60, 40, 90, 5, 40, 2.0, "FRACTIONAL_KNAPSACK"));

        assertAllocations(response, 40, 40, 5, 5);
        assertEquals(90.0, response.totalAllocatedTime(), 1e-9);
        assertWithinBounds(response);
        assertEquals(4.0, response.ratios().get("north"), 1e-9);
        assertEquals(3.5, response.ratios().get("south"), 1e-9);
        assertEquals(2.6, response.ratios().get("east"), 1e-9);
        assertEquals(2.4, response.ratios().get("west"), 1e-9);
    }

    @Test
    void exactPriorityCaseExcludesClearedNorthAndReportsAllFormulaScores() {
        var response = service.optimize(new OptimizeRequest(10, 20, 40, 80, 50, 5, 20, 2.0, "FRACTIONAL_KNAPSACK"));

        assertAllocations(response, 5, 5, 20, 20);
        assertEquals(50.0, response.totalAllocatedTime(), 1e-9);
        assertEquals(2.25, response.ratios().get("north"), 1e-9);
        assertEquals(2.50, response.ratios().get("south"), 1e-9);
        assertEquals(3.00, response.ratios().get("east"), 1e-9);
        assertEquals(4.00, response.ratios().get("west"), 1e-9);
        assertEquals(10.0, response.estimatedVehiclesServed().get("north"), 1e-9);
        assertEquals(0.0, response.remainingVehicles().get("north"), 1e-9);
        assertEquals(10.0, response.estimatedVehiclesServed().get("south"), 1e-9);
        assertEquals(10.0, response.remainingVehicles().get("south"), 1e-9);
        assertEquals(40.0, response.estimatedVehiclesServed().get("east"), 1e-9);
        assertEquals(0.0, response.remainingVehicles().get("east"), 1e-9);
        assertEquals(40.0, response.estimatedVehiclesServed().get("west"), 1e-9);
        assertEquals(40.0, response.remainingVehicles().get("west"), 1e-9);
        assertWithinBounds(response);
    }

    @Test
    void oneDecimalServiceRateIsUsedForAllFourDirections() {
        var response = service.optimize(new OptimizeRequest(100, 100, 100, 100, 40, 0, 40, 0.5, "FRACTIONAL_KNAPSACK"));

        assertEquals(0.5, response.serviceRateVehiclesPerSecond(), 1e-9);
        assertEquals(40.0, response.allocations().get("north"), 1e-9);
        assertEquals(0.0, response.allocations().get("south"), 1e-9);
        assertEquals(0.0, response.allocations().get("east"), 1e-9);
        assertEquals(0.0, response.allocations().get("west"), 1e-9);
        assertEquals(20.0, response.estimatedVehiclesServed().get("north"), 1e-9);
        assertEquals(80.0, response.remainingVehicles().get("north"), 1e-9);
        for (String direction : new String[]{"north", "south", "east", "west"}) {
            assertEquals(1.0, response.ratios().get(direction), 1e-9);
        }
        for (String direction : new String[]{"south", "east", "west"}) {
            assertEquals(0.0, response.estimatedVehiclesServed().get(direction), 1e-9);
            assertEquals(100.0, response.remainingVehicles().get(direction), 1e-9);
        }
    }

    @Test
    void changingGlobalRateChangesEstimatedServiceCapacity() {
        var slow = service.optimize(new OptimizeRequest(100, 100, 100, 100, 40, 0, 40, 0.25, "FRACTIONAL_KNAPSACK"));
        var fast = service.optimize(new OptimizeRequest(100, 100, 100, 100, 40, 0, 40, 0.5, "FRACTIONAL_KNAPSACK"));

        assertEquals(10.0, slow.estimatedVehiclesServed().get("north"), 1e-9);
        assertEquals(20.0, fast.estimatedVehiclesServed().get("north"), 1e-9);
        assertEquals(0.5, slow.ratios().get("north"), 1e-9);
        assertEquals(1.0, fast.ratios().get("north"), 1e-9);
    }

    @Test
    void zeroDemandReceivesNoVehicleServingBenefitOrOptionalTime() {
        var response = service.optimize(new OptimizeRequest(0, 100, 100, 100, 40, 0, 40, 0.5, "FRACTIONAL_KNAPSACK"));

        assertEquals(0.0, response.allocations().get("north"), 1e-9);
        assertEquals(0.0, response.estimatedVehiclesServed().get("north"), 1e-9);
        assertEquals(0.5, response.ratios().get("north"), 1e-9);
        assertEquals(0.0, response.remainingVehicles().get("north"), 1e-9);
        assertTrue(response.totalAllocatedTime() <= response.availableGreenTime());
    }

    @Test
    void allocationStopsWhenTheOnlyWaitingQueueHasBeenServed() {
        var response = service.optimize(new OptimizeRequest(2, 0, 0, 0, 40, 0, 40, 0.5, "FRACTIONAL_KNAPSACK"));

        assertEquals(4.0, response.allocations().get("north"), 1e-9);
        assertEquals(0.0, response.allocations().get("south"), 1e-9);
        assertEquals(0.0, response.allocations().get("east"), 1e-9);
        assertEquals(0.0, response.allocations().get("west"), 1e-9);
        assertEquals(2.0, response.estimatedVehiclesServed().get("north"), 1e-9);
        assertEquals(0.0, response.remainingVehicles().get("north"), 1e-9);
        assertEquals(1.0, response.ratios().get("north"), 1e-9);
        assertEquals(36.0, response.remainingTime(), 1e-9);
    }

    @Test
    void rejectsNonPositiveGlobalServiceRates() {
        for (double invalidRate : new double[]{0.0, -0.5}) {
            var error = assertThrows(IllegalArgumentException.class, () -> service.optimize(
                    new OptimizeRequest(1, 2, 3, 4, 60, 5, 20, invalidRate, "FRACTIONAL_KNAPSACK")));
            assertEquals("Vehicle service rate must be greater than zero.", error.getMessage());
        }
    }

    @Test
    void fractionalKnapsackHonorsBoundsAndTotalBudgetForUnequalQueues() {
        var response = service.optimize(new OptimizeRequest(80, 50, 30, 20, 60, 5, 20, 2.0, "FRACTIONAL_KNAPSACK"));

        assertEquals("Fractional Knapsack", response.algorithmName());
        assertEquals("Queue-Saturated Bounded Fractional Knapsack", response.designTechnique());
        assertEquals(20.0, response.allocations().get("north"), 1e-9);
        assertEquals(20.0, response.allocations().get("south"), 1e-9);
        assertEquals(15.0, response.allocations().get("east"), 1e-9);
        assertEquals(5.0, response.allocations().get("west"), 1e-9);
        assertWithinBounds(response);
        assertEquals(4.0, response.ratios().get("north"), 1e-9);
        assertEquals(136.25, response.totalBenefit(), 1e-9);
    }

    @Test
    void saturatedHighPriorityPhaseLeavesRemainingCapacityForNextRatio() {
        var response = new OptimizationService().optimize(
            new OptimizeRequest(100, 50, 25, 0, 80, 5, 20, 2.0, "FRACTIONAL_KNAPSACK"));

        assertEquals(20.0, response.allocations().get("north"), 1e-9);
        assertEquals(20.0, response.allocations().get("south"), 1e-9);
        assertEquals(12.5, response.allocations().get("east"), 1e-9);
        assertEquals(5.0, response.allocations().get("west"), 1e-9);
        assertEquals(22.5, response.remainingTime(), 1e-9);
        assertWithinBounds(response);
    }

    @Test
    void infeasibleMinimumsAreRejected() {
        var error = assertThrows(IllegalArgumentException.class, () ->
                service.optimize(new OptimizeRequest(1, 2, 3, 4, 39, 10, 20, "FRACTIONAL_KNAPSACK")));
        assertEquals("Available green time must be at least four times the minimum green time.", error.getMessage());
    }

    @Test
    void rejectsMaximumBelowMinimum() {
        assertThrows(IllegalArgumentException.class, () ->
                service.optimize(new OptimizeRequest(1, 2, 3, 4, 60, 10, 9, "FRACTIONAL_KNAPSACK")));
    }

    @Test
    void rejectsMaximumAboveAvailableBudget() {
        assertThrows(IllegalArgumentException.class, () ->
                service.optimize(new OptimizeRequest(1, 2, 3, 4, 60, 5, 61, "FRACTIONAL_KNAPSACK")));
    }

    @Test
    void zeroDemandReceivesMinimumOnlyAndZeroRatioSafely() {
        var response = service.optimize(new OptimizeRequest(0, 0, 0, 0, 60, 5, 20, "FRACTIONAL_KNAPSACK"));

        for (String direction : new String[]{"north", "south", "east", "west"}) {
            assertEquals(5.0, response.allocations().get(direction), 1e-9);
            assertEquals(0.5, response.ratios().get(direction), 1e-9);
        }
        assertEquals(0.0, response.totalBenefit(), 1e-9);
        assertEquals(40.0, response.remainingTime(), 1e-9);
        assertWithinBounds(response);
    }

    @Test
    void zeroOptionalCapacityReturnsMinimumsExactly() {
        var response = service.optimize(new OptimizeRequest(10, 20, 30, 40, 40, 10, 10, "FRACTIONAL_KNAPSACK"));

        for (double allocation : response.allocations().values()) assertEquals(10.0, allocation, 1e-9);
        assertEquals(0.0, response.remainingTime(), 1e-9);
        assertWithinBounds(response);
    }

    @Test
    void explicitZeroMaximumIsARealCapWhenMinimumIsZero() {
        var response = service.optimize(new OptimizeRequest(10, 20, 30, 40, 60, 0, 0, "FRACTIONAL_KNAPSACK"));

        assertEquals(0.0, response.maximumGreenTime(), 1e-9);
        for (double allocation : response.allocations().values()) assertEquals(0.0, allocation, 1e-9);
        assertEquals(60.0, response.remainingTime(), 1e-9);
    }

    @Test
    void invalidAlgorithmIsRejectedRatherThanSilentlyFallingBack() {
        assertThrows(IllegalArgumentException.class, () ->
                service.optimize(new OptimizeRequest(1, 2, 3, 4, 60, 5, 20, "NOT_AN_ALGORITHM")));
    }

    @Test
    void omittedMaximumDefaultsToAvailableBudgetAndLegacyModeRemainsAvailable() {
        var response = service.optimize(new OptimizeRequest(200, 100, 400, 200, 90, 10));
        assertEquals("Proportional Allocation", response.algorithmName());
        assertEquals(90.0, response.maximumGreenTime(), 1e-9);
    }

    private void assertWithinBounds(com.daatraffic.optimizer.dto.OptimizationResponse response) {
        assertTrue(response.totalAllocatedTime() <= response.availableGreenTime() + 1e-9);
        for (double allocation : response.allocations().values()) {
            assertTrue(allocation >= response.minimumGreenTime() - 1e-9);
            assertTrue(allocation <= response.maximumGreenTime() + 1e-9);
        }
    }

    private void assertAllocations(com.daatraffic.optimizer.dto.OptimizationResponse response,
                                   double north, double south, double east, double west) {
        assertEquals(north, response.allocations().get("north"), 1e-7);
        assertEquals(south, response.allocations().get("south"), 1e-7);
        assertEquals(east, response.allocations().get("east"), 1e-7);
        assertEquals(west, response.allocations().get("west"), 1e-7);
    }
}
