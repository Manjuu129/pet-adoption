.PHONY: help clean build test run docker-build docker-run docker-compose-up docker-compose-down k8s-deploy k8s-destroy ansible-setup ansible-deploy format lint

help:
	@echo "PetAdopt Backend - Available Commands"
	@echo "===================================="
	@echo "Local Development:"
	@echo "  make build              - Build the project with Maven"
	@echo "  make test               - Run unit tests"
	@echo "  make run                - Run the application locally"
	@echo "  make clean              - Clean build artifacts"
	@echo ""
	@echo "Docker:"
	@echo "  make docker-build       - Build Docker image"
	@echo "  make docker-run         - Run Docker container"
	@echo "  make docker-compose-up  - Start all services with Docker Compose"
	@echo "  make docker-compose-down - Stop all Docker Compose services"
	@echo ""
	@echo "Kubernetes:"
	@echo "  make k8s-deploy         - Deploy to Kubernetes"
	@echo "  make k8s-destroy        - Remove Kubernetes deployments"
	@echo ""
	@echo "Ansible:"
	@echo "  make ansible-setup      - Setup infrastructure with Ansible"
	@echo "  make ansible-deploy     - Deploy to Kubernetes with Ansible"
	@echo ""
	@echo "Code Quality:"
	@echo "  make format             - Format code with spotless"
	@echo "  make lint               - Run lint checks"
	@echo ""

clean:
	mvn clean
	rm -rf target/
	docker-compose down -v 2>/dev/null || true

build:
	mvn clean package -DskipTests

test:
	mvn test

run:
	mvn spring-boot:run

docker-build:
	docker build -t petadopt/backend:latest -t petadopt/backend:v1.0.0 .
	@echo "Docker image built successfully"

docker-run:
	docker run -p 8080:8080 \
		-e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/petadopt_db \
		-e SPRING_DATASOURCE_USERNAME=petadopt_user \
		-e SPRING_DATASOURCE_PASSWORD=postgres_password \
		petadopt/backend:latest

docker-compose-up:
	docker-compose up -d
	@echo "Waiting for services..."
	@sleep 5
	@docker-compose logs

docker-compose-down:
	docker-compose down
	@echo "Docker Compose services stopped"

k8s-deploy:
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
	@echo "Kubernetes deployment applied"
	@echo "Waiting for pods to be ready..."
	@kubectl wait --for=condition=ready pod -l app=backend -n petadopt-dev --timeout=300s

k8s-destroy:
	kubectl delete -f k8s/
	@echo "Kubernetes resources destroyed"

ansible-setup:
	ansible-playbook -i ansible/inventory/hosts.ini ansible/playbooks/setup-infrastructure.yaml
	ansible-playbook -i ansible/inventory/hosts.ini ansible/playbooks/init-k8s-master.yaml
	ansible-playbook -i ansible/inventory/hosts.ini ansible/playbooks/join-k8s-workers.yaml

ansible-deploy:
	ansible-playbook -i ansible/inventory/hosts.ini ansible/playbooks/deploy-k8s.yaml

format:
	mvn spotless:apply

lint:
	mvn checkstyle:check

.DEFAULT_GOAL := help
