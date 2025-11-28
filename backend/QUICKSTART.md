# PetAdopt Backend - Quick Start Guide

Get the PetAdopt backend running in minutes!

## 30-Second Start (Docker Compose)

```bash
# Clone and navigate
git clone <repo-url>
cd petadopt-backend

# Start everything
docker-compose up -d

# Done! Access at http://localhost:8080
```

## 5-Minute Local Setup

### Prerequisites
- Java 17+, Maven 3.8+, PostgreSQL 13+, Docker, Docker Compose

### Start Services

```bash
# Terminal 1: Start PostgreSQL
docker run --name petadopt-postgres \
  -e POSTGRES_PASSWORD=postgres_password \
  -e POSTGRES_USER=petadopt_user \
  -e POSTGRES_DB=petadopt_db \
  -p 5432:5432 \
  postgres:15-alpine

# Terminal 2: Start Minio
docker run --name petadopt-minio \
  -p 9000:9000 -p 9001:9001 \
  -e MINIO_ACCESS_KEY=minioadmin \
  -e MINIO_SECRET_KEY=minioadmin \
  minio/minio:latest server /data --console-address ":9001"

# Terminal 3: Build and run backend
cd petadopt-backend
mvn clean install
mvn spring-boot:run
```

## Access Points

Once running:

| Service | URL | Default Credentials |
|---------|-----|-------------------|
| API | http://localhost:8080 | N/A |
| Swagger UI | http://localhost:8080/swagger-ui.html | N/A |
| PostgreSQL | localhost:5432 | user: `petadopt_user`, pass: `postgres_password` |
| Minio Console | http://localhost:9001 | user: `minioadmin`, pass: `minioadmin` |

## First API Call

```bash
# Register user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'

# Get current user (use token from login response)
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## Common Commands

```bash
# View logs
docker-compose logs -f backend

# Stop services
docker-compose down

# Rebuild image
docker-compose down
docker-compose up -d --build

# Check health
curl http://localhost:8080/actuator/health

# Run tests
mvn test

# Build with Make
make build
make test
make run
```

## Docker Compose Quick Reference

```bash
# Start
make docker-compose-up

# Stop
make docker-compose-down

# View logs
docker-compose logs -f

# Execute command in container
docker-compose exec backend bash

# Rebuild
docker-compose up -d --build
```

## Kubernetes 5-Minute Deploy

```bash
# Deploy all manifests
kubectl apply -f k8s/

# Wait for backend
kubectl wait --for=condition=ready pod -l app=backend -n petadopt-dev --timeout=300s

# Port forward
kubectl port-forward -n petadopt-dev svc/backend-service 8080:8080

# Access at http://localhost:8080
```

## Makefile Shortcuts

```bash
# Show all available commands
make help

# Local development
make build       # Build project
make test        # Run tests
make run         # Run locally

# Docker
make docker-build         # Build image
make docker-compose-up    # Start Docker Compose

# Kubernetes
make k8s-deploy   # Deploy to K8s
make k8s-destroy  # Remove from K8s

# Ansible
make ansible-setup   # Setup infrastructure
make ansible-deploy  # Deploy with Ansible
```

## Troubleshooting

### Port Already in Use

```bash
# Find and kill process on port 8080
lsof -i :8080
kill -9 <PID>

# Or use different port
docker run -p 8081:8080 petadopt/backend:latest
```

### Database Connection Error

```bash
# Verify PostgreSQL is running
docker exec petadopt-postgres pg_isready -U petadopt_user

# Check logs
docker logs petadopt-postgres

# Reset database
docker rm -f petadopt-postgres
docker-compose up -d postgres
```

### Minio Connection Error

```bash
# Verify Minio is running
docker exec petadopt-minio curl -f http://localhost:9000/minio/health/live

# Access console and check bucket
# http://localhost:9001 (user: minioadmin, pass: minioadmin)
```

## Next Steps

1. Read full [README.md](README.md) for complete documentation
2. Check [DEPLOYMENT-GUIDE.md](DEPLOYMENT-GUIDE.md) for production deployment
3. Review architecture in [ARCHITECTURE.md](ARCHITECTURE.md)
4. Explore API with Swagger UI at http://localhost:8080/swagger-ui.html

## Support

- **Issues**: Check GitHub issues or create new one
- **Documentation**: See README.md and DEPLOYMENT-GUIDE.md
- **API Docs**: Interactive API docs at /swagger-ui.html
