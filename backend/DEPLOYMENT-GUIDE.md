# PetAdopt Backend - Deployment Guide

## Overview

This guide provides comprehensive instructions for deploying the PetAdopt backend system across different environments: local development, Docker, and Kubernetes with Ansible automation.

## Table of Contents

1. [Local Development Setup](#local-development-setup)
2. [Docker Deployment](#docker-deployment)
3. [Kubernetes Deployment](#kubernetes-deployment)
4. [Ansible Automation](#ansible-automation)
5. [Production Considerations](#production-considerations)
6. [Monitoring and Troubleshooting](#monitoring-and-troubleshooting)

---

## Local Development Setup

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- PostgreSQL 13+
- Docker and Docker Compose (optional)
- Git

### Step 1: Clone Repository

```bash
git clone <repository-url>
cd petadopt-backend
```

### Step 2: Setup PostgreSQL

#### Option A: Using Docker

```bash
docker run --name petadopt-postgres \
  -e POSTGRES_PASSWORD=postgres_password \
  -e POSTGRES_USER=petadopt_user \
  -e POSTGRES_DB=petadopt_db \
  -p 5432:5432 \
  -v postgres_data:/var/lib/postgresql/data \
  -d postgres:15-alpine
```

#### Option B: Native Installation

```bash
# Create database
createdb -U postgres petadopt_db

# Create user
createuser -U postgres -P petadopt_user
# (Enter password when prompted)

# Grant privileges
psql -U postgres -d petadopt_db -c "GRANT ALL PRIVILEGES ON DATABASE petadopt_db TO petadopt_user;"
```

### Step 3: Setup Minio

```bash
docker run --name petadopt-minio \
  -p 9000:9000 \
  -p 9001:9001 \
  -e MINIO_ACCESS_KEY=minioadmin \
  -e MINIO_SECRET_KEY=minioadmin \
  -v minio_data:/data \
  -d minio/minio:latest server /data --console-address ":9001"
```

Access Minio Console: http://localhost:9001

### Step 4: Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/petadopt-backend-1.0.0.jar
```

Application will be available at: http://localhost:8080

### Step 5: Verify Setup

- Health check: http://localhost:8080/actuator/health
- API docs: http://localhost:8080/swagger-ui.html
- API endpoints: http://localhost:8080/v3/api-docs

### Step 6: Run Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserRepositoryTest

# Run with coverage
mvn test jacoco:report
```

---

## Docker Deployment

### Prerequisites

- Docker 20.10+
- Docker Compose 1.29+

### Quick Start with Docker Compose

```bash
# Start all services
docker-compose up -d

# Verify services
docker-compose ps

# View logs
docker-compose logs -f backend

# Stop services
docker-compose down

# Remove volumes
docker-compose down -v
```

### Build Docker Image

```bash
# Build image
docker build -t petadopt/backend:latest .

# Build with specific version
docker build -t petadopt/backend:v1.0.0 .

# List images
docker images | grep petadopt
```

### Push to Registry

```bash
# Login to Docker registry
docker login

# Tag image
docker tag petadopt/backend:latest docker.io/yourusername/petadopt-backend:latest

# Push to registry
docker push docker.io/yourusername/petadopt-backend:latest
```

### Run Single Container

```bash
docker run -d \
  --name petadopt-backend \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/petadopt_db \
  -e SPRING_DATASOURCE_USERNAME=petadopt_user \
  -e SPRING_DATASOURCE_PASSWORD=postgres_password \
  -e MINIO_URL=http://minio:9000 \
  --network petadopt-network \
  petadopt/backend:latest
```

### Docker Troubleshooting

```bash
# Check logs
docker logs petadopt-backend

# Check health
docker inspect -f '{{.State.Health}}' petadopt-backend

# Execute command in container
docker exec -it petadopt-backend /bin/bash

# Remove container and rebuild
docker rm -f petadopt-backend
docker build -t petadopt/backend:latest .
```

---

## Kubernetes Deployment

### Prerequisites

- Kubernetes 1.28+
- kubectl configured
- Persistent storage (for PostgreSQL and Minio)
- Container registry access

### Step 1: Prepare Kubernetes Cluster

```bash
# Check cluster status
kubectl cluster-info
kubectl get nodes

# Verify RBAC
kubectl auth can-i create deployments
```

### Step 2: Create Namespaces

```bash
# Apply namespace manifest
kubectl apply -f k8s/00-namespaces.yaml

# Verify namespaces
kubectl get namespaces
```

### Step 3: Configure Secrets

```bash
# Edit secrets file with production values
vim k8s/02-secrets.yaml

# Base64 encode sensitive values
echo -n 'your-password' | base64
# Output: eW91ci1wYXNzd29yZA==

# Apply secrets
kubectl apply -f k8s/02-secrets.yaml

# Verify secrets
kubectl get secrets -n petadopt-dev
```

### Step 4: Apply Storage

```bash
# Create PVCs
kubectl apply -f k8s/03-pvc.yaml

# Verify PVCs
kubectl get pvc -n petadopt-dev
```

### Step 5: Apply Services

```bash
# Create services
kubectl apply -f k8s/04-services.yaml

# Verify services
kubectl get services -n petadopt-dev
```

### Step 6: Deploy Database

```bash
# Deploy PostgreSQL
kubectl apply -f k8s/05-postgres.yaml

# Wait for StatefulSet to be ready
kubectl wait --for=condition=ready pod -l app=postgres \
  -n petadopt-dev --timeout=300s

# Verify deployment
kubectl get statefulsets -n petadopt-dev
kubectl logs -n petadopt-dev -l app=postgres
```

### Step 7: Deploy Object Storage

```bash
# Deploy Minio
kubectl apply -f k8s/06-minio.yaml

# Wait for Minio to be ready
kubectl wait --for=condition=ready pod -l app=minio \
  -n petadopt-dev --timeout=300s

# Verify deployment
kubectl get deployments -n petadopt-dev
```

### Step 8: Deploy Backend

```bash
# Deploy backend application
kubectl apply -f k8s/07-backend-deployment.yaml

# Wait for backend to be ready
kubectl wait --for=condition=ready pod -l app=backend \
  -n petadopt-dev --timeout=300s

# Verify deployment
kubectl get deployments -n petadopt-dev
kubectl logs -n petadopt-dev -l app=backend
```

### Step 9: Apply Autoscaling

```bash
# Apply HPA
kubectl apply -f k8s/08-hpa.yaml

# Monitor HPA status
kubectl get hpa -n petadopt-dev
kubectl describe hpa backend-hpa -n petadopt-dev
```

### Step 10: Apply Ingress

```bash
# Install NGINX Ingress Controller (if not installed)
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.8.1/deploy/static/provider/cloud/deploy.yaml

# Apply ingress rules
kubectl apply -f k8s/09-ingress.yaml

# Verify ingress
kubectl get ingress -n petadopt-dev
kubectl describe ingress petadopt-ingress -n petadopt-dev
```

### Kubernetes Useful Commands

```bash
# Get all resources
kubectl get all -n petadopt-dev

# Describe pod
kubectl describe pod <pod-name> -n petadopt-dev

# View logs
kubectl logs <pod-name> -n petadopt-dev
kubectl logs -f <pod-name> -n petadopt-dev  # Follow logs

# Port forward
kubectl port-forward svc/backend-service 8080:8080 -n petadopt-dev

# Execute command in pod
kubectl exec -it <pod-name> -n petadopt-dev -- /bin/bash

# Get events
kubectl get events -n petadopt-dev

# Scale deployment
kubectl scale deployment backend --replicas=3 -n petadopt-dev

# Check resource usage
kubectl top nodes
kubectl top pods -n petadopt-dev

# Update image
kubectl set image deployment/backend backend=petadopt/backend:v1.0.1 -n petadopt-dev

# Rollback deployment
kubectl rollout history deployment/backend -n petadopt-dev
kubectl rollout undo deployment/backend -n petadopt-dev
```

---

## Ansible Automation

### Prerequisites

- Ansible 2.9+
- SSH access to target servers
- SSH key configured for authentication

### Step 1: Configure Inventory

Edit `ansible/inventory/hosts.ini`:

```ini
[k8s_masters]
k8s-master-1 ansible_host=192.168.1.100

[k8s_workers]
k8s-worker-1 ansible_host=192.168.1.101
k8s-worker-2 ansible_host=192.168.1.102
```

### Step 2: Test Connectivity

```bash
# Test Ansible connectivity
ansible all -i ansible/inventory/hosts.ini -m ping

# Verify Python version
ansible all -i ansible/inventory/hosts.ini -m setup | grep python_version
```

### Step 3: Setup Infrastructure

```bash
# Run infrastructure setup playbook
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/setup-infrastructure.yaml

# Verify installation
ansible all -i ansible/inventory/hosts.ini -m command -a "docker --version"
```

### Step 4: Initialize Kubernetes Master

```bash
# Initialize master node
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/init-k8s-master.yaml

# Verify master
ansible k8s_masters -i ansible/inventory/hosts.ini \
  -m command -a "kubectl get nodes"
```

### Step 5: Join Worker Nodes

```bash
# Join worker nodes to cluster
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/join-k8s-workers.yaml

# Verify cluster
ansible k8s_masters -i ansible/inventory/hosts.ini \
  -m command -a "kubectl get nodes"
```

### Step 6: Deploy Application

```bash
# Deploy to Kubernetes
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/deploy-k8s.yaml

# Verify deployment
ansible k8s_masters -i ansible/inventory/hosts.ini \
  -m command -a "kubectl get deployments -n petadopt-dev"
```

### Ansible Useful Commands

```bash
# Run playbook with verbosity
ansible-playbook -i ansible/inventory/hosts.ini \
  ansible/playbooks/deploy-k8s.yaml -vvv

# Run specific tasks
ansible-playbook -i ansible/inventory/hosts.ini \
  ansible/playbooks/deploy-k8s.yaml \
  --tags "postgres,minio"

# Skip specific tasks
ansible-playbook -i ansible/inventory/hosts.ini \
  ansible/playbooks/deploy-k8s.yaml \
  --skip-tags "ingress"

# Run on specific hosts
ansible-playbook -i ansible/inventory/hosts.ini \
  ansible/playbooks/deploy-k8s.yaml \
  -l k8s_masters
```

---

## Production Considerations

### Security

1. **Secrets Management**
   - Use Kubernetes Secrets with encryption at rest
   - Use External Secrets Operator for advanced management
   - Rotate credentials regularly

2. **Network Security**
   - Enable Network Policies
   - Use TLS/HTTPS for all communications
   - Configure RBAC (Role-Based Access Control)

3. **Pod Security**
   - Run containers as non-root
   - Use read-only root filesystems
   - Enable Pod Security Policies

### Database

1. **Backup Strategy**
   ```bash
   # Create backup
   kubectl exec -it postgres-0 -n petadopt-prod -- \
     pg_dump -U petadopt_user petadopt_db > backup.sql
   ```

2. **Replication**
   - Configure PostgreSQL replication
   - Setup streaming replication to standby

3. **Connection Pooling**
   - Use PgBouncer for connection pooling
   - Configure appropriate pool sizes

### Monitoring

1. **Prometheus & Grafana**
   ```bash
   # Install Prometheus operator
   helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
   helm install prometheus prometheus-community/kube-prometheus-stack
   ```

2. **Logging with ELK/Loki**
   - Setup centralized logging
   - Configure log retention policies

3. **Alerting**
   - Configure alerts for high CPU/memory
   - Setup pod failure alerts
   - Configure application error alerts

### Scaling

1. **Horizontal Pod Autoscaler**
   - Already configured in `k8s/08-hpa.yaml`
   - Monitor HPA metrics

2. **Vertical Pod Autoscaler**
   ```bash
   # Install VPA
   git clone https://github.com/kubernetes/autoscaler.git
   cd autoscaler/vertical-pod-autoscaler
   ./hack/vpa-up.sh
   ```

3. **Cluster Autoscaling**
   - Configure for your cloud provider
   - Set min/max node limits

### High Availability

1. **Multiple Replicas**
   ```bash
   kubectl scale deployment backend --replicas=3 -n petadopt-prod
   ```

2. **Pod Disruption Budgets**
   ```yaml
   apiVersion: policy/v1
   kind: PodDisruptionBudget
   metadata:
     name: backend-pdb
   spec:
     minAvailable: 2
     selector:
       matchLabels:
         app: backend
   ```

3. **Network Policies**
   ```yaml
   apiVersion: networking.k8s.io/v1
   kind: NetworkPolicy
   metadata:
     name: petadopt-network-policy
   spec:
     podSelector: {}
     policyTypes:
     - Ingress
     - Egress
   ```

---

## Monitoring and Troubleshooting

### Common Issues

#### 1. Pod Not Starting

```bash
# Check pod status
kubectl describe pod <pod-name> -n petadopt-dev

# Check logs
kubectl logs <pod-name> -n petadopt-dev

# Check events
kubectl get events -n petadopt-dev --sort-by='.lastTimestamp'
```

#### 2. Database Connection Issues

```bash
# Test connection
kubectl run -it --rm debug --image=ubuntu --restart=Never -- bash
apt-get update && apt-get install -y postgresql-client
psql -h postgres-service -U petadopt_user -d petadopt_db
```

#### 3. Storage Issues

```bash
# Check PVCs
kubectl get pvc -n petadopt-dev
kubectl describe pvc <pvc-name> -n petadopt-dev

# Check PVs
kubectl get pv
kubectl describe pv <pv-name>
```

### Performance Monitoring

```bash
# Check resource usage
kubectl top nodes
kubectl top pods -n petadopt-dev

# Check HPA status
kubectl get hpa -n petadopt-dev -w

# Monitor deployment rollout
kubectl rollout status deployment/backend -n petadopt-dev

# Check metrics
kubectl get --raw /apis/custom.metrics.k8s.io/v1beta1/nodes
```

### Log Aggregation

```bash
# Stream logs from all backend pods
kubectl logs -n petadopt-dev -l app=backend -f --all-containers=true

# Search logs
kubectl logs -n petadopt-dev -l app=backend | grep ERROR

# Export logs
kubectl logs -n petadopt-dev -l app=backend > backend-logs.txt
```

### Health Checks

```bash
# Check application health
curl http://localhost:8080/actuator/health

# Check detailed health
curl http://localhost:8080/actuator/health/details

# Check metrics
curl http://localhost:8080/actuator/metrics

# Check specific metric
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

---

## Quick Reference

### Development Quick Start

```bash
# Start everything
docker-compose up -d

# View logs
docker-compose logs -f

# Stop everything
docker-compose down
```

### Production Deployment

```bash
# Install Ansible
pip install ansible

# Run full deployment
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/setup-infrastructure.yaml && \
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/init-k8s-master.yaml && \
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/join-k8s-workers.yaml && \
ansible-playbook \
  -i ansible/inventory/hosts.ini \
  ansible/playbooks/deploy-k8s.yaml
```

### Useful Shortcuts

```bash
# Set default namespace
kubectl config set-context --current --namespace=petadopt-dev

# Create alias
alias k=kubectl
k get pods
k logs -f <pod-name>
```

---

## Support and Resources

- **Documentation**: See `README.md` for overview
- **API Docs**: http://localhost:8080/swagger-ui.html (when running)
- **Kubernetes Docs**: https://kubernetes.io/docs
- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Ansible Docs**: https://docs.ansible.com

---

## Version History

- **v1.0.0** - Initial release with Kubernetes and Ansible support
