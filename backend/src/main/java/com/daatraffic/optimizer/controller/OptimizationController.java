package com.daatraffic.optimizer.controller;

import com.daatraffic.optimizer.dto.OptimizationResponse;
import com.daatraffic.optimizer.dto.OptimizeRequest;
import com.daatraffic.optimizer.service.OptimizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OptimizationController {
    private final OptimizationService optimizationService;

    public OptimizationController(OptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@Valid @RequestBody OptimizeRequest request) {
        return ResponseEntity.ok(optimizationService.optimize(request));
    }
}
