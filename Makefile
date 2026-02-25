.PHONY: help up down logs build test clean dev

help:
	@echo "HyArchSynth - Requirement Service"
	@echo ""
	@echo "Commands:"
	@echo "  make up       - Start all services"
	@echo "  make down     - Stop all services"
	@echo "  make logs     - View logs"
	@echo "  make build    - Build service"
	@echo "  make test     - Run tests"
	@echo "  make clean    - Clean volumes"
	@echo "  make dev      - Start in dev mode"

up:
	docker-compose -f docker/docker-compose.yml up -d

down:
	docker-compose -f docker/docker-compose.yml down

logs:
	docker-compose -f docker/docker-compose.yml logs -f requirement-service

build:
	docker-compose -f docker/docker-compose.yml build requirement-service

test:
	cd services/requirement && mvn test

clean:
	docker-compose -f docker/docker-compose.yml down -v
	docker system prune -f

dev:
	docker-compose -f docker/docker-compose.yml -f docker/docker-compose.dev.yml up -d

health:
	@echo "Checking service health..."
	@curl -f http://localhost/health && echo " ✅ Nginx OK" || echo " ❌ Nginx FAILED"
	@curl -f http://localhost/api/v1/requirements/stats && echo " ✅ Service OK" || echo " ❌ Service FAILED"