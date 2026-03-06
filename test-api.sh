#!/bin/bash

echo "Testing Multi-Tenant Microservice with Drools"
echo "=============================================="
echo ""

# Test 1: Health Check
echo "1. Health Check:"
curl -s http://localhost:8085/actuator/health | jq .
echo ""

# Test 2: Process Order - High Value (should get 10% discount)
echo "2. Process High Value Order (>$1000):"
curl -s -X POST http://localhost:8085/api/orders/process \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: client1" \
  -d '{
    "orderId": "ORD-001",
    "amount": 1500.0,
    "customerType": "REGULAR"
  }' | jq .
echo ""

# Test 3: Process Order - Premium Customer (should get 15% discount)
echo "3. Process Premium Customer Order:"
curl -s -X POST http://localhost:8085/api/orders/process \
  -H "Content-Type: application/json" \
  -H "X-Tenant-ID: client1" \
  -d '{
    "orderId": "ORD-002",
    "amount": 800.0,
    "customerType": "PREMIUM"
  }' | jq .
echo ""

# Test 4: Get Tenant Config
echo "4. Get Tenant Configuration:"
curl -s http://localhost:8085/api/config/api.rate.limit \
  -H "X-Tenant-ID: client1"
echo ""
echo ""

# Test 5: Get All Configs for Tenant
echo "5. Get All Configs for Client1:"
curl -s http://localhost:8085/api/config \
  -H "X-Tenant-ID: client1" | jq .
echo ""

echo "=============================================="
echo "Tests completed!"
