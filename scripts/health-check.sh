#!/bin/bash

echo "=== HyArchSynth Health Check ==="
echo ""

# Nginx
echo -n "Nginx: "
if curl -sf http://localhost/health > /dev/null; then
    echo "✅ OK"
else
    echo "❌ FAILED"
fi

# Requirement Service
echo -n "Requirement Service: "
if curl -sf http://localhost/api/v1/requirements/stats > /dev/null; then
    echo "✅ OK"
else
    echo "❌ FAILED"
fi

# PostgreSQL
echo -n "PostgreSQL: "
if docker exec hyarchsynth-postgres pg_isready -U hyarchsynth > /dev/null 2>&1; then
    echo "✅ OK"
else
    echo "❌ FAILED"
fi

# Kafka
echo -n "Kafka: "
if docker exec hyarchsynth-kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1; then
    echo "✅ OK"
else
    echo "❌ FAILED"
fi

# Prometheus
echo -n "Prometheus: "
if curl -sf http://localhost:9090/-/healthy > /dev/null; then
    echo "✅ OK"
else
    echo "❌ FAILED"
fi

# Grafana
echo -n "Grafana: "
if curl -sf http://localhost:3000/api/health > /dev/null; then
    echo "✅ OK"
else
    echo "❌ FAILED"
fi

echo ""
echo "=== End Health Check ==="