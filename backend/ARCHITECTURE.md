# PetAdopt Backend - Architecture

## System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         Frontend (Vite)                          │
│                    (Separate Repository)                         │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP/WebSocket
                             ↓
┌─────────────────────────────────────────────────────────────────┐
│                     API Gateway / Ingress                        │
│                     (NGINX / Kubernetes)                         │
└────────────────────────────┬────────────────────────────────────┘
                             │
                ┌────────────┼────────────┐
                ↓            ↓            ↓
        ┌───────────┐  ┌────────────┐  ┌──────────┐
        │ REST API  │  │ WebSocket  │  │Actuator  │
        │ /api/*    │  │ /ws/chat   │  │/actuator │
        └─────┬─────┘  └─────┬──────┘  └────┬─────┘
              └───────────────┼──────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                       │
│                       (Port 8080)                                │
├─────────────────────────────────────────────────────────────────┤
│ ┌──────────────────────────────────────────────────────────┐   │
│ │ Security Layer                                           │   │
│ │ - JwtTokenProvider (JWT generation & validation)        │   │
│ │ - JwtAuthenticationFilter (Request authentication)      │   │
│ │ - SecurityConfig (Spring Security configuration)        │   │
│ └──────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│ ┌──────────────────────────────────────────────────────────┐   │
│ │ Controllers / REST Endpoints                             │   │
│ │ - AuthController       (Authentication)                 │   │
│ │ - PetController        (Pet CRUD)                        │   │
│ │ - ApplicationController (Adoption applications)         │   │
│ │ - FileController       (File upload/download)           │   │
│ │ - ChatController (REST) (Chat history)                  │   │
│ │ - WebSocket ChatController (Real-time chat)            │   │
│ └──────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│ ┌──────────────────────────────────────────────────────────┐   │
│ │ Services (Business Logic)                                │   │
│ │ - AuthService           (User authentication)            │   │
│ │ - PetService            (Pet management)                 │   │
│ │ - ApplicationService    (Application workflow)           │   │
│ │ - BackgroundCheckService (Async background checks)      │   │
│ │ - FileService           (Minio/S3 file operations)      │   │
│ │ - ChatService           (Message persistence)            │   │
│ │ - CustomUserDetailsService (User lookup)                │   │
│ └──────────────────────────────────────────────────────────┘   │
├─────────────────────────────────────────────────────────────────┤
│ ┌──────────────────────────────────────────────────────────┐   │
│ │ Repositories (Data Access Layer)                         │   │
│ │ - UserRepository                                         │   │
│ │ - ShelterRepository                                      │   │
│ │ - PetRepository                                          │   │
│ │ - ApplicationRepository                                  │   │
│ │ - BackgroundCheckRepository                             │   │
│ │ - HealthRecordRepository                                │   │
│ │ - ChatMessageRepository                                 │   │
│ └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                ┌─────────────┼─────────────┐
                ↓             ↓             ↓
        ┌─────────────┐ ┌──────────┐ ┌──────────┐
        │PostgreSQL   │ │Minio/S3  │ │Actuator  │
        │(Port 5432)  │ │(Port 9000)│ │Metrics   │
        └─────────────┘ └──────────┘ └──────────┘
```

## Component Architecture

### 1. Domain Models (Entities)

**User** - Application user with role-based access
- id, email, password, firstName, lastName
- role (USER, SHELTER, ADMIN)
- contact info, profile data
- relationships: shelter (OneToOne), applications (OneToMany), messages (OneToMany)

**Shelter** - Organization managing pet adoptions
- id, organizationName, registrationNumber
- contact info, location
- relationships: user (OneToOne), pets (OneToMany)

**Pet** - Available pet for adoption
- id, name, species, breed, gender, age
- description, images, location
- status (AVAILABLE, ADOPTED, PENDING_ADOPTION, UNAVAILABLE)
- relationships: shelter (ManyToOne), applications (OneToMany), healthRecords (OneToMany)

**Application** - Adoption application submitted by user
- id, userId, petId
- status (SUBMITTED, UNDER_REVIEW, BACKGROUND_CHECK_PENDING, APPROVED, REJECTED, ADOPTED)
- answers (questionnaire responses)
- relationships: user (ManyToOne), pet (ManyToOne), backgroundCheck (OneToOne), messages (OneToMany)

**BackgroundCheck** - Background verification for applicant
- id, applicationId
- status (PENDING, IN_PROGRESS, PASSED, FAILED, FLAGGED)
- reportUrl, checkResult, externalCheckId
- relationships: application (OneToOne)

**ChatMessage** - Real-time communication between users
- id, senderId, receiverId, applicationId
- message, isRead
- relationships: sender (ManyToOne), receiver (ManyToOne), application (ManyToOne)

**HealthRecord** - Pet medical/health documentation
- id, petId, recordType, fileUrl, notes
- relationships: pet (ManyToOne)

### 2. Service Layer

**AuthService**
- User registration and login
- JWT token generation and refresh
- User profile retrieval

**PetService**
- Pet CRUD operations
- Pet search and filtering
- Pet status management

**ApplicationService**
- Application submission
- Status workflow management
- Application queries by user/shelter

**BackgroundCheckService**
- Asynchronous background check processing (@Async)
- External API integration
- Result persistence

**FileService**
- File upload to Minio/S3
- File download
- File deletion

**ChatService**
- Message persistence
- Chat history retrieval
- Conversation management

**CustomUserDetailsService**
- User lookup for Spring Security
- UserDetails implementation

### 3. API Endpoints

#### Authentication (`/api/auth`)
```
POST   /auth/register         - Register new user
POST   /auth/login            - Login user
POST   /auth/refresh          - Refresh access token
GET    /auth/me               - Get current user
```

#### Pets (`/api/pets`)
```
GET    /pets                  - List available pets
GET    /pets/{id}             - Get pet details
GET    /pets/search           - Search pets (with filters)
POST   /pets                  - Create pet (Shelter)
PUT    /pets/{id}             - Update pet (Shelter)
DELETE /pets/{id}             - Delete pet (Shelter)
PATCH  /pets/{id}/status      - Update pet status (Shelter)
```

#### Applications (`/api/applications`)
```
POST   /applications          - Submit application
GET    /applications/{id}     - Get application details
GET    /applications/user/{userId}     - User's applications
GET    /applications/shelter/{shelterId} - Shelter's applications
PUT    /applications/{id}/status       - Update status (Shelter)
DELETE /applications/{id}    - Withdraw application
```

#### Chat (`/api/chat`)
```
GET    /chat/{applicationId}  - Get chat history
GET    /chat/conversation     - Get user conversation
PUT    /chat/{messageId}/read - Mark message as read
GET    /chat/{applicationId}/unread-count - Unread count
```

#### Files (`/api/files`)
```
POST   /files/upload          - Upload file
GET    /files/{filename}      - Download file
DELETE /files/{filename}      - Delete file
```

#### WebSocket (`/ws/chat`)
```
SEND   /app/chat/send         - Send chat message
SEND   /app/chat/typing/{appId} - Typing indicator
SEND   /app/chat/read/{appId}/{userId} - Mark as read
TOPIC  /topic/chat/{applicationId}  - Subscribe for messages
```

### 4. Database Schema

```
users
├── id (PK)
├── email (UNIQUE)
├── password
├── firstName, lastName
├── role (ENUM)
├── phone, address, city, state, zipCode
├── profileImageUrl, bio
├── isActive, emailVerified
├── createdAt, updatedAt

shelters
├── id (PK)
├── user_id (FK, UNIQUE)
├── organizationName
├── registrationNumber
├── description
├── contact info
├── location
├── media URLs
├── createdAt, updatedAt

pets
├── id (PK)
├── shelter_id (FK)
├── name, species, breed, gender, age
├── description, location
├── imageUrl, status
├── health info (dateOfBirth, color, weight, microchipId)
├── createdAt, updatedAt

pet_images
├── pet_id (FK)
├── image_url

health_records
├── id (PK)
├── pet_id (FK)
├── recordType, fileUrl, fileName, notes
├── createdAt, updatedAt

applications
├── id (PK)
├── user_id (FK)
├── pet_id (FK)
├── status (ENUM)
├── rejectReason
├── createdAt, updatedAt

application_answers
├── application_id (FK)
├── question, answer

background_checks
├── id (PK)
├── application_id (FK, UNIQUE)
├── status (ENUM)
├── reportUrl, checkResult
├── externalCheckId
├── createdAt, updatedAt

chat_messages
├── id (PK)
├── sender_id (FK)
├── receiver_id (FK)
├── application_id (FK)
├── message
├── isRead
├── createdAt
```

## Technology Stack

### Backend
- **Framework**: Spring Boot 3.3.0
- **Language**: Java 17
- **Build**: Maven 3.8+
- **Database**: PostgreSQL 15
- **ORM**: Spring Data JPA
- **Migrations**: Flyway
- **Authentication**: JWT (jjwt 0.12.3)
- **File Storage**: Minio 8.5.9 / AWS S3
- **API Documentation**: Springdoc OpenAPI 2.2.0
- **Security**: Spring Security + BCrypt

### WebSocket
- **Protocol**: STOMP over WebSocket
- **Messaging**: Spring Messaging
- **Message Broker**: In-memory SimpleBroker

### Infrastructure
- **Containerization**: Docker
- **Container Registry**: Docker Hub
- **Orchestration**: Kubernetes 1.28+
- **Infrastructure Automation**: Ansible 2.9+

### Monitoring
- **Health Checks**: Spring Boot Actuator
- **Metrics**: Spring Boot Metrics
- **Logging**: SLF4J + Logback

## Data Flow Examples

### User Registration
```
Client → POST /api/auth/register
       → AuthController.register()
       → AuthService.register()
       → UserRepository.save()
       → PostgreSQL
       → Generate JWT tokens
       → Response with tokens + user info
```

### Pet Adoption Application
```
Client → POST /api/applications
       → ApplicationController.submitApplication()
       → ApplicationService.createApplication()
       → Application + BackgroundCheck saved
       → BackgroundCheckService.performBackgroundCheck() [@Async]
       → External API call (simulated)
       → Update application status
       → WebSocket notification to shelter
```

### Real-time Chat
```
Client1 → WebSocket /ws/chat (connect)
       → Subscribe to /topic/chat/{applicationId}
Client1 → SEND /app/chat/send
       → ChatController.sendMessage()
       → ChatService.saveMessage() (persistence)
       → messagingTemplate.convertAndSend()
       → All subscribed clients receive message
```

## Security Architecture

### Authentication Flow
```
1. User logs in with email + password
2. AuthController verifies credentials via Spring Security
3. JwtTokenProvider generates JWT tokens:
   - Access Token (15 min)
   - Refresh Token (7 days)
4. Client stores tokens
5. Client includes "Authorization: Bearer <token>" in requests
6. JwtAuthenticationFilter validates token
7. User principal loaded from SecurityContext
```

### Authorization
- **Role-Based Access Control (RBAC)**:
  - `USER` - Can apply for pets, chat with shelters
  - `SHELTER` - Can manage pets, applications, view applicants
  - `ADMIN` - Full system access

- **Method-Level Security**:
  ```java
  @PreAuthorize("hasRole('SHELTER')")  // Only shelters
  @PreAuthorize("isAuthenticated()")   // Any authenticated user
  ```

## Scaling Considerations

### Horizontal Scaling
- Stateless backend design enables easy scaling
- Session data stored in PostgreSQL
- JWT tokens eliminate session management
- Load balancer distributes requests

### Database Scaling
- PostgreSQL replication for read scaling
- Connection pooling with HikariCP
- Read replicas for analytics queries
- Partitioning for large tables

### File Storage
- Minio/S3 provides unlimited scalability
- CDN integration for static assets
- Multipart upload for large files

### Caching
- Session cache
- Pet listings cache
- User profile cache
- Cache invalidation on updates

## Monitoring & Observability

### Health Checks
- Liveness probe: `/actuator/health/liveness`
- Readiness probe: `/actuator/health/readiness`
- Component health: Database, Minio connectivity

### Metrics Exposed
- JVM memory, CPU, GC stats
- Request counts, response times
- Database connection pool stats
- Custom business metrics

### Logging
- Structured logging with SLF4J
- Log levels: ERROR, WARN, INFO, DEBUG
- Request/response logging for debugging
- Centralized log aggregation ready

## Deployment Topology

### Local Development
```
Developer Machine
├── Spring Boot App (localhost:8080)
├── PostgreSQL (localhost:5432)
└── Minio (localhost:9000)
```

### Docker Compose
```
Docker Host
├── Backend Container
├── PostgreSQL Container
└── Minio Container
```

### Kubernetes Production
```
Kubernetes Cluster
├── Master Node(s)
│   └── API Server, Scheduler, Controller
└── Worker Node(s)
    ├── Backend Pod(s) × 3
    ├── PostgreSQL StatefulSet
    └── Minio Deployment
```

## Future Enhancements

1. **Message Queue** - RabbitMQ for async processing
2. **Caching Layer** - Redis for distributed caching
3. **Search Engine** - Elasticsearch for advanced pet search
4. **Machine Learning** - Recommendation engine
5. **Analytics** - Data warehouse for insights
6. **Mobile App** - Native iOS/Android apps
7. **Third-party Integration** - Vet clinics, pet stores
8. **Payment Gateway** - Adoption fees/donations
