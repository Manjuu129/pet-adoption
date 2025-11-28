# PetAdopt Backend

Production-ready REST + WebSocket backend for pet adoption platform built with Spring Boot 3.x, Java 17, PostgreSQL, Minio, and Kubernetes.

## Features

✅ **Spring Boot 3.x** with Java 17+
✅ **REST API** with comprehensive endpoints
✅ **WebSocket** for real-time chat
✅ **JWT** authentication with refresh tokens
✅ **PostgreSQL** database with Flyway migrations
✅ **Minio/S3** file storage integration
✅ **Role-based access control** (USER, SHELTER, ADMIN)
✅ **Background checks** with async processing
✅ **API Documentation** with Swagger/OpenAPI
✅ **Kubernetes** ready with manifests and HPA
✅ **Health checks** and metrics with Actuator
✅ **Production-grade** configuration and deployment

## Project Structure

```
petadopt-backend/
├── src/
│   ├── main/
│   │   ├── java/com/petadopt/
│   │   │   ├── PetAdoptApplication.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── WebSocketConfig.java
│   │   │   │   ├── MinioConfig.java
│   │   │   │   └── OpenAPIConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── PetController.java
│   │   │   │   ├── ApplicationController.java
│   │   │   │   ├── FileController.java
│   │   │   │   └── ChatController.java
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── Shelter.java
│   │   │   │   ├── Pet.java
│   │   │   │   ├── Application.java
│   │   │   │   ├── BackgroundCheck.java
│   │   │   │   ├── ChatMessage.java
│   │   │   │   └── HealthRecord.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── PetRepository.java
│   │   │   │   ├── ApplicationRepository.java
│   │   │   │   ├── BackgroundCheckRepository.java
│   │   │   │   └── ChatRepository.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── PetService.java
│   │   │   │   ├── ApplicationService.java
│   │   │   │   ├── BackgroundCheckService.java
│   │   │   │   ├── FileService.java
│   │   │   │   ├── ChatService.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java
│   │   │   │   └── JwtAuthenticationFilter.java
│   │   │   ├── websocket/
│   │   │   │   └── ChatController.java
│   │   │   └── dto/
│   │   │       ├── UserDTO.java
│   │   │       ├── PetDTO.java
│   │   │       ├── ApplicationDTO.java
│   │   │       ├── ChatMessageDTO.java
│   │   │       ├── BackgroundCheckDTO.java
│   │   │       ├── AuthRequest.java
│   │   │       └── AuthResponse.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │           └── V1__initial_schema.sql
│   └── test/
│       ├── java/com/petadopt/
│       └── resources/
│           └── application.yml
├── k8s/
│   ├── 00-namespaces.yaml
│   ├── 01-configmap.yaml
│   ├── 02-secrets.yaml
│   ├── 03-pvc.yaml
│   ├── 04-services.yaml
│   ├── 05-postgres.yaml
│   ├── 06-minio.yaml
│   ├── 07-backend-deployment.yaml
│   ├── 08-hpa.yaml
│   └── 09-ingress.yaml
├── ansible/
│   ├── ansible.cfg
│   ├── inventory/
│   │   └── hosts.ini
│   └── playbooks/
│       ├── setup-infrastructure.yaml
│       ├── init-k8s-master.yaml
│       ├── join-k8s-workers.yaml
│       └── deploy-k8s.yaml
├── Dockerfile
├── .dockerignore
├── pom.xml
└── README.md
```

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 13+
- Minio or AWS S3 (for file storage)
- Docker & Docker Compose (for containerization)
- Kubernetes 1.28+ (for K8s deployment)
- Ansible 2.9+ (for infrastructure automation)

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repo-url>
   cd petadopt-backend
   ```

2. **Setup PostgreSQL**
   ```bash
   docker run --name postgres \
     -e POSTGRES_PASSWORD=postgres_password \
     -e POSTGRES_USER=petadopt_user \
     -e POSTGRES_DB=petadopt_db \
     -p 5432:5432 \
     -d postgres:15-alpine
   ```

3. **Setup Minio**
   ```bash
   docker run -p 9000:9000 -p 9001:9001 \
     -e MINIO_ACCESS_KEY=minioadmin \
     -e MINIO_SECRET_KEY=minioadmin \
     minio/minio:latest server /data --console-address ":9001"
   ```

4. **Build the project**
   ```bash
   mvn clean install
   ```

5. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   Application will be available at: `http://localhost:8080`

6. **Access Swagger UI**
   ```
   http://localhost:8080/swagger-ui.html
   ```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user
- `POST /api/auth/refresh` - Refresh access token
- `GET /api/auth/me` - Get current user

### Pets
- `GET /api/pets` - List all available pets
- `GET /api/pets/{id}` - Get pet details
- `GET /api/pets/search` - Search pets
- `POST /api/pets` - Create pet (Shelter only)
- `PUT /api/pets/{id}` - Update pet (Shelter only)
- `DELETE /api/pets/{id}` - Delete pet (Shelter only)

### Applications
- `POST /api/applications` - Submit application
- `GET /api/applications/{id}` - Get application details
- `GET /api/applications/user/{userId}` - Get user applications
- `GET /api/applications/shelter/{shelterId}` - Get shelter applications
- `PUT /api/applications/{id}/status` - Update application status
- `DELETE /api/applications/{id}` - Withdraw application

### Chat
- `GET /api/chat/{applicationId}` - Get chat history
- `GET /api/chat/conversation` - Get conversation between users
- `PUT /api/chat/{messageId}/read` - Mark message as read

### Files
- `POST /api/files/upload` - Upload file
- `GET /api/files/{filename}` - Download file
- `DELETE /api/files/{filename}` - Delete file

### WebSocket
- `WS /ws/chat` - WebSocket endpoint for real-time chat

## Database Schema

Flyway migrations are in `src/main/resources/db/migration/`. The initial schema includes:

- **users** - User accounts with role-based access
- **shelters** - Shelter organizations
- **pets** - Available pets
- **pet_images** - Multiple images per pet
- **health_records** - Pet health records
- **applications** - Pet adoption applications
- **background_checks** - Background check results
- **chat_messages** - Real-time chat messages

## Configuration

### Environment Variables

```bash
DB_PASSWORD=petadopt_password          # PostgreSQL password
JWT_SECRET=your-long-random-secret-key # JWT signing secret
MINIO_URL=http://localhost:9000        # Minio/S3 URL
MINIO_ACCESS_KEY=minioadmin            # Minio access key
MINIO_SECRET_KEY=minioadmin            # Minio secret key
```

### application.yml Configuration

See `src/main/resources/application.yml` for detailed configuration options including:

- Database connection
- JWT expiration
- Minio/S3 settings
- CORS configuration
- Logging levels

## Docker Deployment

### Build Docker Image

```bash
docker build -t petadopt/backend:latest .
```

### Run with Docker Compose

```bash
docker-compose up -d
```

### Push to Registry

```bash
docker tag petadopt/backend:latest docker.io/petadopt/backend:latest
docker push docker.io/petadopt/backend:latest
```

## Kubernetes Deployment

### Prerequisites

- Kubernetes 1.28+
- kubectl configured
- Docker registry access
- Persistent volume support

### Deploy to Kubernetes

1. **Update secrets and configurations**
   ```bash
   # Edit k8s/02-secrets.yaml with production credentials
   # Edit k8s/01-configmap.yaml if needed
   ```

2. **Apply manifests**
   ```bash
   kubectl apply -f k8s/
   ```

3. **Verify deployment**
   ```bash
   kubectl get deployments -n petadopt-dev
   kubectl get pods -n petadopt-dev
   kubectl logs -n petadopt-dev -l app=backend
   ```

4. **Access the application**
   ```bash
   kubectl port-forward -n petadopt-dev svc/backend-service 8080:8080
   # Application available at http://localhost:8080
   ```

## Ansible Automation

### Setup Infrastructure

1. **Configure inventory**
   ```bash
   # Edit ansible/inventory/hosts.ini with your servers
   ```

2. **Run infrastructure setup**
   ```bash
   ansible-playbook -i ansible/inventory/hosts.ini \
     ansible/playbooks/setup-infrastructure.yaml
   ```

3. **Initialize Kubernetes master**
   ```bash
   ansible-playbook -i ansible/inventory/hosts.ini \
     ansible/playbooks/init-k8s-master.yaml
   ```

4. **Join worker nodes**
   ```bash
   ansible-playbook -i ansible/inventory/hosts.ini \
     ansible/playbooks/join-k8s-workers.yaml
   ```

5. **Deploy to Kubernetes**
   ```bash
   ansible-playbook -i ansible/inventory/hosts.ini \
     ansible/playbooks/deploy-k8s.yaml
   ```

## Testing

### Run Unit Tests

```bash
mvn test
```

### Run Integration Tests

```bash
mvn verify
```

### Run Specific Test Class

```bash
mvn test -Dtest=UserRepositoryTest
```

## Monitoring and Metrics

### Health Checks

- Liveness probe: `http://localhost:8080/actuator/health/liveness`
- Readiness probe: `http://localhost:8080/actuator/health/readiness`
- Full health: `http://localhost:8080/actuator/health`

### Metrics

```bash
curl http://localhost:8080/actuator/metrics
```

## Security

- JWT-based authentication with access and refresh tokens
- BCrypt password hashing
- Role-based access control (RBAC)
- CORS configuration
- HTTPS support in production
- Kubernetes network policies recommended

## Troubleshooting

### Database connection issues
```bash
# Check PostgreSQL status
kubectl get pods -n petadopt-dev -l app=postgres
kubectl logs -n petadopt-dev -l app=postgres
```

### Backend pod not starting
```bash
kubectl describe pod -n petadopt-dev -l app=backend
kubectl logs -n petadopt-dev -l app=backend
```

### Minio connection issues
```bash
# Access Minio console
kubectl port-forward -n petadopt-dev svc/minio-service 9000:9000
```

## Production Checklist

- [ ] Update JWT secret in secrets
- [ ] Configure real S3 credentials (not Minio)
- [ ] Set production database credentials
- [ ] Configure proper CORS origins
- [ ] Enable HTTPS/TLS in Ingress
- [ ] Set resource limits appropriately
- [ ] Configure backup strategy for PostgreSQL
- [ ] Setup monitoring and alerting
- [ ] Configure log aggregation
- [ ] Plan disaster recovery strategy

## License

MIT License

## Support

For issues and questions, please open a GitHub issue.
