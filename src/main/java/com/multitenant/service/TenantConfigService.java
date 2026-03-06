package com.multitenant.service;

import com.multitenant.config.TenantContext;
import com.multitenant.entity.TenantConfig;
import com.multitenant.exception.ResourceNotFoundException;
import com.multitenant.repository.TenantConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TenantConfigService {
    
    private final TenantConfigRepository tenantConfigRepository;
    
    @Transactional(readOnly = true)
    @Cacheable(value = "tenantConfig", key = "#tenantId + '_' + #configKey")
    public String getConfigValue(String tenantId, String configKey) {
        return tenantConfigRepository
                .findByTenantIdAndConfigKeyAndActive(tenantId, configKey, true)
                .map(TenantConfig::getConfigValue)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Configuration not found for tenant: " + tenantId + ", key: " + configKey));
    }
    
    @Transactional(readOnly = true)
    public String getCurrentTenantConfig(String configKey) {
        String tenantId = TenantContext.getTenantId();
        return getConfigValue(tenantId, configKey);
    }
    
    @Transactional(readOnly = true)
    public List<TenantConfig> getAllConfigsForTenant(String tenantId) {
        return tenantConfigRepository.findByTenantIdAndActive(tenantId, true);
    }
    
    @Transactional
    public TenantConfig saveConfig(TenantConfig config) {
        log.info("Saving configuration for tenant: {}", config.getTenantId());
        return tenantConfigRepository.save(config);
    }
}
