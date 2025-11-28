# PetAdopt Backend - Project Index

## 📋 Documentation

### Getting Started
- **[QUICKSTART.md](QUICKSTART.md)** - 30-second start guide, basic commands
- **[README.md](README.md)** - Complete overview, features, API endpoints, configuration
- **[ARCHITECTURE.md](ARCHITECTURE.md)** - System design, component architecture, data flow
- **[DEPLOYMENT-GUIDE.md](DEPLOYMENT-GUIDE.md)** - Detailed deployment instructions for all environments

### Quick Reference
- **[Makefile](Makefile)** - Common commands and automation

---

## 🏗️ Project Structure

### Source Code (`src/`)

#### Main Application (`src/main/java/com/petadopt/`)
```
com/petadopt/
├── PetAdoptApplication.java         # Spring Boot entry point
├── config/
│   ├── SecurityConfig.java          # Spring Security & CORS configuration
│   ├── WebSocketConfig.java         # WebSocket/STOMP configuration
│   ├── MinioConfig.java             # Minio S3 client configuration
│   └── OpenAPIConfig.java           # Swagger/OpenAPI documentation
├── controller/
│   ├── AuthController.java          # Authentication endpoints (/api/auth)
│   ├── PetController.java           # Pet management endpoints (/api/pets)
│   ├── ApplicationController.java    # Application workflow endpoints
│   ├── FileController.java          # File upload/download endpoints (/api/files)
│   ├── ChatController.java (REST)   # Chat history endpoints (/api/chat)
│   └── websocket/ChatController.java # WebSocket chat handler (/ws/chat)
├── model/
│   ├── User.java                    # User entity (UserDetails implementation)
│   ├── Shelter.java                 # Shelter/Organization entity
│   ├── Pet.java                     # Pet entity
│   ├── Application.java             # Adoption application entity
│   ├── BackgroundCheck.java         # Background check entity
│   ├── ChatMessage.java             # Chat message entity
│   ├── HealthRecord.java            # Pet health record entity
│   ├── UserRole.java                # Enum: USER, SHELTER, ADMIN
│   ├── PetStatus.java               # Enum: AVAILABLE, ADOPTED, etc.
│   ├── ApplicationStatus.java        # Enum: SUBMITTED, APPROVED, etc.
│   └── BackgroundCheckStatus.java   # Enum: PENDING, PASSED, FAILED, etc.
├── repository/
│   ├── UserRepository.java          # User database operations
│   ├── ShelterRepository.java        # Shelter database operations
│   ├── PetRepository.java           # Pet database operations + search
│   ├── ApplicationRepository.java    # Application database operations
│   ├── BackgroundCheckRepository.java # Background check operations
│   ├── HealthRecordRepository.java   # Health record operations
│   └── ChatMessageRepository.java    # Chat message operations
├── service/
│   ├── AuthService.java             # Authentication business logic
│   ├── PetService.java              # Pet management business logic
│   ├── ApplicationService.java       # Application workflow logic
│   ├── BackgroundCheckService.java   # Async background check processing
│   ├── FileService.java             # File upload/download logic
│   ├── ChatService.java             # Chat messaging logic
│   └── CustomUserDetailsService.java # Spring Security user lookup
├── security/
│   ├── JwtTokenProvider.java        # JWT generation & validation
│   └── JwtAuthenticationFilter.java  # Request authentication filter
├── dto/
│   ├── UserDTO.java                 # User data transfer object
│   ├── PetDTO.java                  # Pet data transfer object
│   ├── ApplicationDTO.java          # Application data transfer object
│   ├── BackgroundCheckDTO.java      # Background check DTO
│   ├── ChatMessageDTO.java          # Chat message DTO
│   ├── AuthRequest.java             # Login/Register request
│   └── AuthResponse.java            # Auth response with tokens
└── websocket/
    └── ChatController.java          # WebSocket message handlers
```

#### Resources (`src/main/resources/`)
```
resources/
├── application.yml                  # Development configuration
├── application-dev.yml              # Dev-specific config
├── application-prod.yml             # Production config
└── db/migration/
    └── V1__initial_schema.sql       # Flyway database migrations
```

#### Tests (`src/test/`)
```
test/
├── java/com/petadopt/
│   └── [Test classes for services, controllers, repositories]
└── resources/
    └── application.yml              # Test configuration
```

### Docker & Kubernetes (`k8s/` & `docker/`)
```
Dockerfile                          # Multi-stage Docker build
.dockerignore                       # Docker build exclusions
docker-compose.yml                  # Local dev environment
k8s/
├── 00-namespaces.yaml             # Kubernetes namespaces
├── 01-configmap.yaml              # Application configuration
├── 02-secrets.yaml                # Sensitive credentials
├── 03-pvc.yaml                    # Persistent volumes
├── 04-services.yaml               # Kubernetes services
├── 05-postgres.yaml               # PostgreSQL StatefulSet
├── 06-minio.yaml                  # Minio object storage
├── 07-backend-deployment.yaml     # Backend deployment
├── 08-hpa.yaml                    # Horizontal pod autoscaler
└── 09-ingress.yaml                # Ingress routing rules
```

### Ansible Automation (`ansible/`)
```
ansible/
├── ansible.cfg                     # Ansible configuration
├── inventory/
│   └── hosts.ini                   # Cluster inventory (IPs, groups)
└── playbooks/
    ├── setup-infrastructure.yaml   # Docker, kubectl, Helm installation
    ├── init-k8s-master.yaml        # Initialize Kubernetes master
    ├── join-k8s-workers.yaml       # Join worker nodes to cluster
    └── deploy-k8s.yaml             # Deploy applications to K8s
```

### Root Files
```
pom.xml                             # Maven project configuration
Makefile                            # Build automation commands
deploy.sh                           # Deployment automation script
.gitignore                          # Git exclusions
README.md                           # Project overview
QUICKSTART.md                       # Quick start guide
DEPLOYMENT-GUIDE.md                 # Detailed deployment instructions
ARCHITECTURE.md                     # System architecture documentation
```

---

## 🚀 Quick Commands

### Development
```bash
# Build project
make build
mvn clean install

# Run locally
make run
mvn spring-boot:run

# Run tests
make test
mvn test

# Format code
make format
```

### Docker
```bash
# Build image
make docker-build
docker build -t petadopt/backend:latest .

# Docker Compose
make docker-compose-up      # Start all services
make docker-compose-down    # Stop services
```

### Kubernetes
```bash
# Deploy to K8s
make k8s-deploy
kubectl apply -f k8s/

# Destroy deployment
make k8s-destroy
kubectl delete -f k8s/
```

### Ansible
```bash
# Setup infrastructure
make ansible-setup

# Deploy with Ansible
make ansible-deploy

# Or run individual playbooks:
ansible-playbook -i ansible/inventory/hosts.ini ansible/playbooks/deploy-k8s.yaml
```

---

## 📡 API Overview

### Base URL
- Development: `http://localhost:8080`
- Production: `https://api.petadopt.com`

### Authentication
```
Header: Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

### Main Endpoint Groups
| Endpoint | Purpose | Auth Required |
|----------|---------|---------------|
| `/api/auth` | User authentication | No (register/login) |
| `/api/pets` | Pet listings & management | Yes (create/edit) |
| `/api/applications` | Adoption applications | Yes |
| `/api/chat` | Chat history REST API | Yes |
| `/api/files` | File upload/download | Yes |
| `/ws/chat` | Real-time WebSocket chat | Yes |
| `/actuator` | Health & metrics | No |
| `/swagger-ui.html` | API documentation | No |

### Example Requests
See [QUICKSTART.md](QUICKSTART.md) or [README.md](README.md) for examples.

---

## 🗄️ Database

### PostgreSQL Schema
- 8 main tables: users, shelters, pets, applications, background_checks, chat_messages, health_records, pet_images
- Relationships: OneToOne, OneToMany, ManyToOne
- Indexes on frequently queried columns
- Flyway migrations in `src/main/resources/db/migration/`

### Migrations
```bash
# Migrations run automatically on startup
# To add new migration:
# 1. Create file: src/main/resources/db/migration/V2__new_feature.sql
# 2. Application applies on next startup
```

---

## 🔒 Security Features

- **JWT Authentication**: Access + Refresh tokens
- **BCrypt Password Hashing**: Secure password storage
- **Spring Security**: Role-based access control (USER, SHELTER, ADMIN)
- **CORS Configuration**: Cross-origin resource sharing
- **Input Validation**: DTO validation with @Valid
- **SQL Injection Prevention**: Parameterized queries via JPA
- **HTTPS/TLS**: Enabled in production (Kubernetes Ingress)

---

## 📊 Configuration

### Environment Variables (Production)
```bash
DB_PASSWORD              # PostgreSQL password
JWT_SECRET              # JWT signing secret (256-bit min)
MINIO_URL               # Minio/S3 endpoint
MINIO_ACCESS_KEY        # Minio access key
MINIO_SECRET_KEY        # Minio secret key
```

### Application Properties
See `src/main/resources/application.yml` for full configuration:
- Database connection pooling
- JWT expiration times
- Minio/S3 settings
- File upload limits
- CORS allowed origins
- Logging levels

---

## 🏥 Health & Monitoring

### Health Endpoints
```
GET /actuator/health                # Overall health
GET /actuator/health/liveness       # Liveness probe (K8s)
GET /actuator/health/readiness      # Readiness probe (K8s)
GET /actuator/metrics               # All metrics
```

### Metrics Available
- JVM memory, CPU, GC statistics
- HTTP request counts & response times
- Database connection pool stats
- Custom business metrics

---

## 📚 Dependencies

### Core
- Spring Boot 3.3.0
- Spring Data JPA
- Spring Security
- Spring WebSocket
- PostgreSQL Driver
- Flyway (migrations)

### API & Documentation
- Springdoc OpenAPI 2.2.0 (Swagger)
- Jakarta Validation

### Authentication
- JJWT 0.12.3 (JWT library)

### File Storage
- Minio 8.5.9
- AWS SDK S3

### Utilities
- Lombok (code generation)
- Apache Commons IO

### Testing
- JUnit 5
- Mockito
- Spring Test
- Testcontainers

---

## 🔄 Development Workflow

1. **Clone Repository**
   ```bash
   git clone <repo-url>
   cd petadopt-backend
   ```

2. **Setup Local Environment**
   ```bash
   make docker-compose-up
   ```

3. **Make Changes**
   - Modify code in `src/main/java`
   - Tests in `src/test/java`

4. **Test Locally**
   ```bash
   make test
   mvn spring-boot:run
   ```

5. **Deploy**
   ```bash
   make docker-build
   make k8s-deploy
   ```

---

## 📖 Further Reading

1. **[Spring Boot Documentation](https://spring.io/projects/spring-boot)** - Official Spring Boot docs
2. **[Spring Data JPA](https://spring.io/projects/spring-data-jpa)** - ORM framework
3. **[Spring Security](https://spring.io/projects/spring-security)** - Authentication/Authorization
4. **[JWT Introduction](https://jwt.io/introduction)** - JWT concept explanation
5. **[Kubernetes Documentation](https://kubernetes.io/docs)** - K8s official docs
6. **[Docker Documentation](https://docs.docker.com)** - Container documentation
7. **[Ansible Documentation](https://docs.ansible.com)** - Automation platform docs

---

## ✅ Checklist for New Developers

- [ ] Read [QUICKSTART.md](QUICKSTART.md)
- [ ] Setup local environment with docker-compose
- [ ] Run existing tests
- [ ] Make a test API call
- [ ] Read [ARCHITECTURE.md](ARCHITECTURE.md)
- [ ] Explore controller endpoints
- [ ] Review entity relationships
- [ ] Check security configuration
- [ ] Understand JWT flow
- [ ] Read [DEPLOYMENT-GUIDE.md](DEPLOYMENT-GUIDE.md)

---

## 🆘 Troubleshooting

### Can't connect to PostgreSQL
```bash
docker logs petadopt-postgres
docker exec petadopt-postgres pg_isready -U petadopt_user
```

### Minio connection fails
```bash
curl -f http://localhost:9000/minio/health/live
docker logs petadopt-minio
```

### Backend won't start
```bash
mvn clean install
mvn spring-boot:run
# Check logs for errors
```

### K8s deployment stuck
```bash
kubectl describe pod <pod-name> -n petadopt-dev
kubectl logs <pod-name> -n petadopt-dev
```

See [DEPLOYMENT-GUIDE.md](DEPLOYMENT-GUIDE.md) for more troubleshooting.

---

**Last Updated**: November 28, 2025  
**Version**: 1.0.0  
**Status**: Production Ready
