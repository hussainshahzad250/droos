package com.multitenant.repository;

import com.multitenant.entity.TenantConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantConfigRepository extends JpaRepository<TenantConfig, Long> {
    
    List<TenantConfig> findByTenantIdAndActive(String tenantId, Boolean active);
    
    Optional<TenantConfig> findByTenantIdAndConfigKeyAndActive(
            String tenantId, String configKey, Boolean active);
}
