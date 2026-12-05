package com.daatraffic.optimizer.service;

import com.daatraffic.optimizer.dto.OptimizeRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationTest {
    private static OptimizationService service;

    @BeforeAll
    static void setup() {
        service = new OptimizationService();
    }

    @Test
    void missingFieldUsesFrontendValidationMessage() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> service.optimize(new OptimizeRequest(null, 2, 3, 4, 60, 5)));
        assertEquals("north is required and must be a number.", exception.getMessage());
    }

    @Test
    void negativeTrafficIsRejected() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> service.optimize(new OptimizeRequest(-1, 2, 3, 4, 60, 5)));
        assertEquals("Traffic values must be non-negative.", exception.getMessage());
    }

    @Test
    void insufficientCapacityIsRejected() {
        var exception = assertThrows(IllegalArgumentException.class,
                () -> service.optimize(new OptimizeRequest(1, 2, 3, 4, 19, 5)));
        assertEquals("Available green time must be at least four times the minimum green time.", exception.getMessage());
    }
}
