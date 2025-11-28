#!/bin/bash

set -e

echo "================================"
echo "PetAdopt Backend Deployment"
echo "================================"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}✓${NC} $1"
}

print_error() {
    echo -e "${RED}✗${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}!${NC} $1"
}

# Check prerequisites
check_prerequisites() {
    echo -e "\n${YELLOW}Checking prerequisites...${NC}"
    
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed"
        exit 1
    fi
    print_status "Docker found"
    
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed"
        exit 1
    fi
    print_status "Docker Compose found"
    
    if ! command -v kubectl &> /dev/null; then
        print_warning "kubectl is not installed (required for K8s deployment)"
    else
        print_status "kubectl found"
    fi
}

# Build Docker image
build_docker_image() {
    echo -e "\n${YELLOW}Building Docker image...${NC}"
    docker build -t petadopt/backend:latest -t petadopt/backend:v1.0.0 .
    print_status "Docker image built successfully"
}

# Start local development environment
start_local_dev() {
    echo -e "\n${YELLOW}Starting local development environment...${NC}"
    docker-compose up -d
    
    # Wait for services to be ready
    echo "Waiting for services to start..."
    sleep 10
    
    # Check health
    if [ "$(docker inspect -f '{{.State.Health.Status}}' petadopt-backend)" == "healthy" ]; then
        print_status "Backend is healthy"
        echo -e "\n${GREEN}Services are running:${NC}"
        echo "  API: http://localhost:8080"
        echo "  Swagger UI: http://localhost:8080/swagger-ui.html"
        echo "  PostgreSQL: localhost:5432"
        echo "  Minio: http://localhost:9001"
    else
        print_error "Backend is not healthy yet. Check logs with: docker logs petadopt-backend"
    fi
}

# Stop local development environment
stop_local_dev() {
    echo -e "\n${YELLOW}Stopping local development environment...${NC}"
    docker-compose down
    print_status "Services stopped"
}

# Deploy to Kubernetes
deploy_to_k8s() {
    echo -e "\n${YELLOW}Deploying to Kubernetes...${NC}"
    
    if ! command -v kubectl &> /dev/null; then
        print_error "kubectl is not installed"
        exit 1
    fi
    
    read -p "Enter namespace (dev/prod): " namespace
    
    if [ "$namespace" != "dev" ] && [ "$namespace" != "prod" ]; then
        print_error "Invalid namespace. Choose 'dev' or 'prod'"
        exit 1
    fi
    
    echo "Deploying to namespace: $namespace"
    
    # Apply manifests
    kubectl apply -f k8s/00-namespaces.yaml
    kubectl apply -f k8s/01-configmap.yaml
    kubectl apply -f k8s/02-secrets.yaml
    kubectl apply -f k8s/03-pvc.yaml
    kubectl apply -f k8s/04-services.yaml
    kubectl apply -f k8s/05-postgres.yaml
    kubectl apply -f k8s/06-minio.yaml
    kubectl apply -f k8s/07-backend-deployment.yaml
    kubectl apply -f k8s/08-hpa.yaml
    kubectl apply -f k8s/09-ingress.yaml
    
    print_status "Kubernetes manifests applied"
    
    # Wait for deployments
    echo "Waiting for deployments to be ready..."
    kubectl wait --for=condition=available --timeout=300s \
        deployment/backend -n petadopt-$namespace
    
    print_status "Backend deployment is ready"
}

# Run tests
run_tests() {
    echo -e "\n${YELLOW}Running tests...${NC}"
    mvn test
    print_status "Tests completed"
}

# Show logs
show_logs() {
    echo -e "\n${YELLOW}Showing logs...${NC}"
    docker logs -f petadopt-backend
}

# Main menu
show_menu() {
    echo -e "\n${YELLOW}Select an action:${NC}"
    echo "1. Build Docker image"
    echo "2. Start local development (docker-compose)"
    echo "3. Stop local development"
    echo "4. Deploy to Kubernetes"
    echo "5. Run tests"
    echo "6. Show logs"
    echo "7. Exit"
    read -p "Enter choice [1-7]: " choice
}

# Main execution
check_prerequisites

if [ $# -eq 0 ]; then
    # Interactive mode
    while true; do
        show_menu
        case $choice in
            1) build_docker_image ;;
            2) start_local_dev ;;
            3) stop_local_dev ;;
            4) deploy_to_k8s ;;
            5) run_tests ;;
            6) show_logs ;;
            7) print_status "Exiting"; exit 0 ;;
            *) print_error "Invalid choice" ;;
        esac
    done
else
    # Command line mode
    case $1 in
        build)
            build_docker_image
            ;;
        start)
            start_local_dev
            ;;
        stop)
            stop_local_dev
            ;;
        deploy)
            deploy_to_k8s
            ;;
        test)
            run_tests
            ;;
        logs)
            show_logs
            ;;
        *)
            echo "Usage: $0 [build|start|stop|deploy|test|logs]"
            exit 1
            ;;
    esac
fi
