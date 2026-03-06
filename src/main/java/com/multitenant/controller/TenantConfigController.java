package com.multitenant.controller;

import com.multitenant.config.TenantContext;
import com.multitenant.entity.TenantConfig;
import com.multitenant.service.TenantConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class TenantConfigController {
    
    private final TenantConfigService tenantConfigService;
    
    @GetMapping
    public ResponseEntity<List<TenantConfig>> getAllConfigs() {
        String tenantId = TenantContext.getTenantId();
        log.info("Fetching all configs for tenant: {}", tenantId);
        return ResponseEntity.ok(tenantConfigService.getAllConfigsForTenant(tenantId));
    }
    
    @GetMapping("/{key}")
    public ResponseEntity<String> getConfigValue(@PathVariable String key) {
        String tenantId = TenantContext.getTenantId();
        log.info("Fetching config key: {} for tenant: {}", key, tenantId);
        return ResponseEntity.ok(tenantConfigService.getConfigValue(tenantId, key));
    }
    
    @PostMapping
    public ResponseEntity<TenantConfig> saveConfig(@RequestBody TenantConfig config) {
        log.info("Saving config for tenant: {}", config.getTenantId());
        return ResponseEntity.ok(tenantConfigService.saveConfig(config));
    }
}
