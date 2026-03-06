# Multi-Tenant Microservice with Spring Boot & Drools

A production-ready microservice implementation with multi-tenancy, Drools rule engine, and comprehensive security.

## Features

- **Multi-Tenancy**: Tenant isolation via HTTP headers with configurable settings per client
- **Drools Integration**: Business rules engine for dynamic decision-making
- **Security**: OAuth2/JWT authentication, role-based access control, audit logging
- **Exception Handling**: Global exception handler with structured error responses
- **Database**: PostgreSQL with Flyway migrations
- **Monitoring**: Spring Actuator endpoints for health checks and metrics

## Architecture

### Multi-Tenancy Strategy
- **Discriminator Column**: Single database with tenant_id column
- **Tenant Context**: ThreadLocal-based tenant identification
- **Configuration**: Per-tenant settings stored in `tenant_config` table

### Security Compliance
- OAuth2 Resource Server with JWT validation
- Role-based access control (@PreAuthorize)
- Audit logging for all operations
- HTTPS recommended for production
- Input validation with Bean Validation

## Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- OAuth2 provider (Keycloak, Auth0, etc.)

## Database Setup

```sql
CREATE DATABASE multitenant_db;
CREATE USER multitenant_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE multitenant_db TO multitenant_user;
```

## Configuration

### Environment Variables

```bash
DB_USERNAME=postgres
DB_PASSWORD=your_password
JWT_ISSUER_URI=https://your-auth-server/realms/multitenant
JWT_JWK_SET_URI=https://your-auth-server/realms/multitenant/protocol/openid-connect/certs
```

### Tenant Configuration

Tenants are configured in the `tenant_config` table:

```sql
INSERT INTO tenant_config (tenant_id, tenant_name, config_key, config_value, active) 
VALUES ('client1', 'Client One', 'api.rate.limit', '1000', true);
```

## Running the Application

```bash
# Development
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
mvn clean package
java -jar target/microservice-1.0.0.jar --spring.profiles.active=prod
```

## API Usage

### Authentication
All API calls require a valid JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### Tenant Identification
Include tenant ID in request header:
```
X-Tenant-ID: client1
```

### Example: Process Order with Drools

```bash
curl -X POST http://localhost:8080/api/orders/process \
  -H "Authorization: Bearer <token>" \
  -H "X-Tenant-ID: client1" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-001",
    "amount": 1500.0,
    "customerType": "PREMIUM"
  }'
```

Response:
```json
{
  "orderId": "ORD-001",
  "amount": 1500.0,
  "customerType": "PREMIUM",
  "discount": 15.0,
  "discountReason": "Premium customer discount",
  "valid": true
}
```

## Drools Rules

Rules are defined in `src/main/resources/rules/sample-rules.drl`:

- High value order discount (>$1000): 10% off
- Premium customer discount (>$500): 15% off
- Order validation rules

### Adding Custom Rules

1. Create/modify `.drl` files in `src/main/resources/rules/`
2. Update `DroolsConfig.java` to load new rule files
3. Restart the application

## Security Best Practices

1. **Use HTTPS** in production
2. **Rotate JWT secrets** regularly
3. **Enable rate limiting** per tenant
4. **Monitor audit logs** for suspicious activity
5. **Encrypt sensitive data** at rest
6. **Use prepared statements** (JPA handles this)
7. **Validate all inputs** with Bean Validation
8. **Implement CORS** properly for web clients

## Database Choice: PostgreSQL

**Why PostgreSQL?**
- Excellent multi-tenancy support (schemas, row-level security)
- JSONB for flexible tenant configurations
- Strong ACID compliance
- Mature ecosystem and tooling
- Cost-effective for multi-tenant applications

**Alternatives:**
- **MySQL**: Good alternative, slightly less feature-rich
- **MongoDB**: For document-based multi-tenancy
- **Oracle**: Enterprise features but expensive

## Monitoring

Health check:
```bash
curl http://localhost:8080/actuator/health
```

Metrics:
```bash
curl http://localhost:8080/actuator/metrics
```

## Testing

```bash
mvn test
```

## Production Deployment Checklist

- [ ] Configure production database credentials
- [ ] Set up OAuth2 provider (Keycloak/Auth0)
- [ ] Enable HTTPS/TLS
- [ ] Configure rate limiting
- [ ] Set up monitoring and alerting
- [ ] Enable audit logging
- [ ] Configure backup strategy
- [ ] Set up CI/CD pipeline
- [ ] Review security configurations
- [ ] Load test with expected traffic

## License

MIT
