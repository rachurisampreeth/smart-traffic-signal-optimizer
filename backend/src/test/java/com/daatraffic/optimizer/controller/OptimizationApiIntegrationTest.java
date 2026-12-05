package com.daatraffic.optimizer.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
class OptimizationApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsProportionalAllocationsUsingExistingApiContract() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":200,"south":100,"east":400,"west":200,
                                 "availableGreenTime":90,"minimumGreenTime":10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allocations.north").value(20.0))
                .andExpect(jsonPath("$.allocations.south").value(10.0))
                .andExpect(jsonPath("$.allocations.east").value(40.0))
                .andExpect(jsonPath("$.allocations.west").value(20.0))
                .andExpect(jsonPath("$.totalAllocatedTime").value(90.0));
    }

    @Test
    void explicitlySelectsQueueSaturatedFractionalKnapsackAndReturnsItsModel() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":80,"south":50,"east":30,"west":20,
                                 "availableGreenTime":60,"minimumGreenTime":5,
                                 "maximumGreenTime":20,"serviceRateVehiclesPerSecond":2.0,
                                 "algorithm":"FRACTIONAL_KNAPSACK"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithmName").value("Fractional Knapsack"))
                .andExpect(jsonPath("$.designTechnique").value("Queue-Saturated Bounded Fractional Knapsack"))
                .andExpect(jsonPath("$.maximumGreenTime").value(20.0))
                .andExpect(jsonPath("$.serviceRateVehiclesPerSecond").value(2.0))
                .andExpect(jsonPath("$.allocations.north").value(20.0))
                .andExpect(jsonPath("$.allocations.south").value(20.0))
                .andExpect(jsonPath("$.allocations.east").value(15.0))
                .andExpect(jsonPath("$.allocations.west").value(5.0))
                .andExpect(jsonPath("$.ratios.north").value(4.0))
                .andExpect(jsonPath("$.totalBenefit").value(136.25))
                .andExpect(jsonPath("$.totalAllocatedTime").value(60.0));
    }

    @Test
    void reportsTheEstimatedDischargeAllocationForTheReportedCase() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":100,"south":200,"east":300,"west":400,
                                 "availableGreenTime":100,"minimumGreenTime":10,
                                 "maximumGreenTime":100,"serviceRateVehiclesPerSecond":2.0,
                                 "algorithm":"FRACTIONAL_KNAPSACK"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.algorithmName").value("Fractional Knapsack"))
                .andExpect(jsonPath("$.maximumGreenTime").value(100.0))
                .andExpect(jsonPath("$.serviceRateVehiclesPerSecond").value(2.0))
                .andExpect(jsonPath("$.allocations.north").value(10.0))
                .andExpect(jsonPath("$.allocations.south").value(10.0))
                .andExpect(jsonPath("$.allocations.east").value(10.0))
                .andExpect(jsonPath("$.allocations.west").value(70.0))
                .andExpect(jsonPath("$.ratios.north").value(2.5))
                .andExpect(jsonPath("$.ratios.west").value(4.0))
                .andExpect(jsonPath("$.totalBenefit").value(240.0))
                .andExpect(jsonPath("$.totalAllocatedTime").value(100.0));
    }

    @Test
    void usesSubmittedDecimalServiceRateInsteadOfConfiguredDefault() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":100,"south":100,"east":100,"west":100,
                                 "availableGreenTime":40,"minimumGreenTime":0,
                                 "maximumGreenTime":40,"serviceRateVehiclesPerSecond":0.25,
                                 "algorithm":"FRACTIONAL_KNAPSACK"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceRateVehiclesPerSecond").value(0.25))
                .andExpect(jsonPath("$.ratios.north").value(0.5))
                .andExpect(jsonPath("$.allocations.north").value(40.0))
                .andExpect(jsonPath("$.totalBenefit").value(20.0))
                .andExpect(jsonPath("$.estimatedVehiclesServed.north").value(10.0))
                .andExpect(jsonPath("$.estimatedVehiclesServed.south").value(0.0))
                .andExpect(jsonPath("$.estimatedVehiclesServed.east").value(0.0))
                .andExpect(jsonPath("$.estimatedVehiclesServed.west").value(0.0));
    }

    @Test
    void rejectsZeroSubmittedServiceRate() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":1,"south":1,"east":1,"west":1,
                                 "availableGreenTime":40,"minimumGreenTime":0,
                                 "serviceRateVehiclesPerSecond":0,
                                 "algorithm":"FRACTIONAL_KNAPSACK"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Vehicle service rate must be greater than zero."));
    }

    @Test
    void returnsReadableValidationErrorForInfeasibleMinimum() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":1,"south":2,"east":3,"west":4,
                                 "availableGreenTime":30,"minimumGreenTime":10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Available green time must be at least four times the minimum green time."))
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void allowsConfiguredLocalFrontendOrigin() throws Exception {
        mockMvc.perform(post("/api/optimize")
                        .header("Origin", "http://localhost:1001")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"north":1,"south":1,"east":1,"west":1,
                                 "availableGreenTime":60,"minimumGreenTime":0}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:1001"));
    }
}