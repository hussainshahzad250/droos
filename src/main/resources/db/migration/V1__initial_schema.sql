-- Create tenant_config table
CREATE TABLE tenant_config (
    id BIGSERIAL PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    tenant_name VARCHAR(255) NOT NULL,
    config_key VARCHAR(255) NOT NULL,
    config_value TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT uk_tenant_config UNIQUE (tenant_id, config_key)
);

CREATE INDEX idx_tenant_config_tenant_id ON tenant_config(tenant_id);
CREATE INDEX idx_tenant_config_active ON tenant_config(active);

-- Insert sample tenant configurations
INSERT INTO tenant_config (tenant_id, tenant_name, config_key, config_value, active) VALUES
('client1', 'Client One', 'api.rate.limit', '1000', true),
('client1', 'Client One', 'feature.drools.enabled', 'true', true),
('client1', 'Client One', 'notification.email', 'client1@example.com', true),
('client2', 'Client Two', 'api.rate.limit', '500', true),
('client2', 'Client Two', 'feature.drools.enabled', 'true', true),
('client2', 'Client Two', 'notification.email', 'client2@example.com', true);

-- Create audit log table for security compliance
CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    tenant_id VARCHAR(100) NOT NULL,
    user_id VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id VARCHAR(255),
    details TEXT,
    ip_address VARCHAR(45),
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_log_tenant_id ON audit_log(tenant_id);
CREATE INDEX idx_audit_log_timestamp ON audit_log(timestamp);
CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
