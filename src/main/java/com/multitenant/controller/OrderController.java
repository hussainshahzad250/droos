package com.multitenant.controller;

import com.multitenant.dto.OrderRequest;
import com.multitenant.service.DroolsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final DroolsService droolsService;
    
    @PostMapping("/process")
    public ResponseEntity<OrderRequest> processOrder(@Valid @RequestBody OrderRequest orderRequest) {
        log.info("Processing order: {}", orderRequest.getOrderId());
        OrderRequest processedOrder = droolsService.applyRules(orderRequest);
        if (!processedOrder.getValid()) {
            log.warn("Order validation failed: {}", processedOrder.getValidationMessage());
        }
        return ResponseEntity.ok(processedOrder);
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Order service is running");
    }
}
