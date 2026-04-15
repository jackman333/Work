# Pet Hospital Management System

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-6.0+-red.svg)](https://redis.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## Project Introduction

A comprehensive pet hospital management system based on Spring Boot, implementing the complete pet medical service process management, including user management, appointment registration, medical records, inventory management, financial management, and integrated AI intelligent assistant module, providing a comprehensive informatization solution for pet hospitals.

### Core Features

- 🏥 **Complete Hospital Management Process**: Full coverage of appointment registration, diagnosis, prescription, and billing
- 🤖 **AI Intelligent Assistance**: Intelligent consultation assistant based on RAG technology, providing professional medical advice
- 🔐 **Secure and Reliable**: Spring Security + JWT authentication, RBAC permission control
- ⚡ **High-Performance Concurrency**: Dual solution with local lock/distributed lock, ensuring appointment concurrency safety
- 📊 **Real-time Monitoring**: WebSocket inventory warning, real-time data push
- 🐳 **Containerized Deployment**: Support Docker one-click deployment, quick environment setup
- 📱 **Responsive Design**: Support streaming AI dialogue, real-time response experience

## System Architecture

### Technology Stack

| Category | Technology | Version | Description |
|----------|-----------|---------|-------------|
| Core Framework | Spring Boot | 3.4.1 | Application development framework |
| Persistence Layer | MyBatis-Plus | 3.5.14 | ORM framework |
| Security Framework | Spring Security + JWT | - | Authentication and authorization |
| Database | MySQL | 8.0+ | Relational database |
| Cache | Redis | 6.0+ | Distributed cache |
| AI Framework | Spring AI | 1.0.0 | AI integration framework |
| Large Language Model | Zhipu AI GLM-5 | - | Dialogue model |
| Vector Database | Redis Vector Store | - | Knowledge base storage |
| Distributed Lock | Redisson | - | Distributed lock implementation |
| Containerization | Docker | - | Container deployment |
| Build Tool | Maven | 3.8+ | Project build management |

### Module Structure

```
Pet-Hospital/
├── AiChat/          # AI intelligent chat assistant module
├── appointment/     # Appointment management module
├── common/          # Common utility module
├── finance/         # Financial management module
├── inventory/       # Inventory management module
├── pet/             # Pet management module
├── system/          # System management module (user permission)
├── treatment/       # Treatment management module
├── src/             # Main application module
└── start/           # Startup module
```

## Core Function Modules

### 1. System Management Module (system)
- **User Authentication**: Employee login, pet owner login/registration
- **Permission Management**: Fine-grained permission control based on RBAC model
- **Role Management**: Admin, doctor, nurse, pet owner
- **Operation Log**: System operation records and audit

#### Login Authentication Mechanism
The system uses JWT (JSON Web Token) for stateless authentication with the following features:

**Dual User Type Authentication**:
- **Employee Authentication** (STAFF): Contains user ID, username, role list, permission list
- **Pet Owner Authentication** (OWNER): Contains user ID, username, automatically granted ROLE_OWNER role

**Authentication Flow**:
1. User login → Verify username and password (BCrypt encryption)
2. Generate JWT Token → Contains user type, ID, permission information
3. Request interception → JwtTokenFilter parses Token
4. Permission verification → Spring Security performs method-level permission control

**Security Features**:
- Automatic Token expiration validation
- Stateless design, supports horizontal scaling
- Fine-grained permission control (method-level @PreAuthorize)
- CORS cross-origin configuration support

### 2. Pet Management Module (pet)
- **Pet Information Management**: Add, edit, query pet basic information
- **Pet Owner Management**: Owner information maintenance and association
- **Vaccine Records**: Pet vaccine inoculation records management

### 3. Appointment Management Module (appointment)
- **Doctor Schedule**: Doctor visiting time management
- **Online Appointment**: Pet owner online appointment registration
- **Appointment Management**: Doctor confirmation, cancellation of appointments
- **Status Management**: Appointment process management based on state machine

#### Appointment Function Details

**State Machine Management**:
The appointment system uses state machine pattern to manage appointment lifecycle, ensuring legal state transitions:

```
State Transition Diagram:
PENDING (Pending Confirmation)
    ├─ DOCTOR_CONFIRM → CONFIRMED (Confirmed)
    ├─ USER_CANCEL → CANCELLED (Cancelled)
    └─ EXPIRE → EXPIRED (Expired)

CONFIRMED (Confirmed)
    ├─ COMPLETE → COMPLETED (Completed)
    └─ USER_CANCEL → CANCELLED (Cancelled)
```

**Concurrency Safety Mechanism**:
The system provides two lock solutions, with local lock as the default:

**Local Lock Solution** (Primary):
- **Implementation**: ReentrantLock + ConcurrentHashMap
- **Lock Granularity**: Doctor ID + Appointment Date + Time Slot
- **Fair Lock Mode**: Acquire locks in request order to avoid starvation
- **Timeout Mechanism**: Wait 10 seconds, lock automatically expires after 30 seconds
- **Auto Cleanup**: Daemon thread periodically cleans up expired and idle locks
- **Use Case**: Single-instance deployment, high performance, no Redis dependency

**Distributed Lock Solution** (Optional):
- **Implementation**: Redisson
- **Lock Granularity**: Doctor ID + Appointment Date + Time Slot
- **Watchdog Mechanism**: Automatic renewal to prevent lock expiration during business execution
- **Use Case**: Multi-instance deployment, requires Redis support

**Appointment Process**:
1. Query doctor schedule → Get available time slots
2. Apply for lock → Prevent concurrency conflicts
3. Verify slot status → Confirm availability
4. Create appointment → Generate appointment number (APT prefix)
5. Deduct slot quantity → Update schedule table
6. Release lock → Allow other users to book

**Scheduled Tasks**:
- Automatic expiration handling: Scans expired appointments at 0:00, 12:00, 18:00 daily
- Automatic slot release: Expired/cancelled appointments automatically release slots

### 4. Treatment Management Module (treatment)
- **Consultation Management**: Pet consultation records
- **Medical Records**: Electronic medical record creation and maintenance
- **Inspection Items**: Inspection items and price management
- **Prescription Management**: Electronic prescription issuance and management

### 5. Inventory Management Module (inventory)
- **Medicine Management**: Medicine information maintenance
- **Inventory Monitoring**: Inventory warning and management
- **Inventory Records**: Inbound, outbound, transfer records
- **Supplier Management**: Supplier information maintenance

### 6. Financial Management Module (finance)
- **Bill Management**: Treatment cost settlement
- **Income Statistics**: Income trend analysis
- **Payment Methods**: Multiple payment methods support

### 7. AI Intelligent Assistant Module (AiChat)
- **Intelligent Consultation**: Knowledge-based intelligent Q&A
- **Streaming Dialogue**: Real-time response dialogue experience
- **Conversation Management**: Historical dialogue records management
- **Knowledge Retrieval**: Knowledge enhancement based on RAG technology

## System Features

1. **Modular Design**: Adopts Maven multi-module architecture, each module with clear responsibilities, easy to maintain and extend
2. **Security**: Authentication and authorization system based on Spring Security
3. **Intelligence**: Integrates AI-assisted diagnosis to improve service quality
4. **Real-time**: WebSocket inventory warning, streaming AI dialogue
5. **Reliability**: Local lock mechanism ensures concurrent operation safety
6. **Scalability**: Modular design facilitates function expansion, can be split into microservices in the future

## Quick Start

### Environment Requirements

| Software | Version Required | Description |
|----------|-----------------|-------------|
| JDK | 17+ | Java development environment |
| Maven | 3.8+ | Project build tool |
| MySQL | 8.0+ | Database |
| Redis | 6.0+ | Cache service |
| Docker (Optional) | 20.10+ | Containerized deployment |

### Local Development Deployment

1. **Clone the project**
   ```bash
   git clone <project address>
   cd Pet-Hospital
   ```

2. **Configure database**
   ```sql
   -- Create database
   CREATE DATABASE pet_hospital CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   
   -- Import initialization script
   USE pet_hospital;
   SOURCE init-sql/pet_hospital.sql;
   ```

3. **Modify configuration file**
   
   Edit [start/src/main/resources/application.yml](start/src/main/resources/application.yml):
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/pet_hospital
       username: root
       password: your_password
     data:
       redis:
         host: localhost
         port: 6379
   ```

4. **Build the project**
   ```bash
   mvn clean package -DskipTests
   ```

5. **Start the service**
   ```bash
   java -jar start/target/start-1.0.0.jar
   ```
   
   Or run directly with Maven:
   ```bash
   cd start
   mvn spring-boot:run
   ```

### Docker Deployment (Recommended)

#### One-Click Deployment

```bash
# Build and start all services
docker-compose up -d

# View service status
docker-compose ps

# View logs
docker-compose logs -f backend
```

#### Service Access

- **Backend Service**: http://localhost:8080
- **MySQL**: localhost:3306 (Username: root, Password: root123)
- **Redis**: localhost:6379

For detailed Docker deployment instructions, please refer to [DEPLOYMENT.md](DEPLOYMENT.md).

### System Access
- **Backend Management**: `http://localhost:8080`
- **API Documentation**: `http://localhost:8080/swagger-ui.html` (if configured)
- **Health Check**: `http://localhost:8080/actuator/health` (if configured)

## Interface Description

### Authentication Interfaces
- `POST /auth/user/login` - Employee login
- `POST /auth/owner/login` - Pet owner login
- `POST /auth/owner/register` - Pet owner registration

### AI Chat Interfaces
- `POST /api/ai/chat` - Synchronous dialogue
- `GET /api/ai/chat/stream` - Streaming dialogue
- `GET /api/ai/conversation/list` - Get conversation list

### Appointment Interfaces
- `GET /appointment/owner/page` - View doctor schedule
- `POST /appointment/owner/add` - Make appointment
- `GET /appointment/owner/get` - View my appointments

### Pet Management Interfaces
- `POST /pet/add` - Add pet
- `GET /pet/list` - View pet list

### Treatment Interfaces
- `POST /treatment/consultation` - Create consultation
- `POST /treatment/record` - Create medical record
- `POST /treatment/prescription` - Issue prescription

### Inventory Interfaces
- `GET /inventory/list` - Query inventory
- `POST /inventory/inbound` - Inbound operation
- `GET /inventory/alert` - Inventory warning

### Financial Interfaces
- `POST /finance/settle` - Settle bill
- `GET /finance/income/stats` - Income statistics

## Database Design

### Core Data Tables

| Table Name | Description | Main Fields |
|-----------|-------------|------------|
| user | User table | id, username, password, role_id |
| pet_owner | Pet owner table | id, name, phone, address |
| pet | Pet table | id, name, species, breed, owner_id |
| appointment | Appointment table | id, appointment_no, owner_id, doctor_id, status |
| medical_record | Medical record table | id, pet_id, doctor_id, diagnosis |
| prescription | Prescription table | id, record_id, medicine_id, quantity |
| inventory | Inventory table | id, medicine_id, quantity, alert_threshold |
| bill | Bill table | id, bill_no, total_amount, payment_status |

For detailed database design, please refer to [init-sql/pet_hospital.sql](init-sql/pet_hospital.sql).

## Development Guide

### Project Structure

```
Pet-Hospital/
├── common/              # Common module
│   ├── config/         # Common configuration (Redis, MyBatis, Async)
│   ├── enums/          # Enum classes
│   ├── exception/      # Exception handling
│   └── result/         # Unified response encapsulation
├── system/             # System management module
│   ├── config/         # Security configuration
│   ├── controller/     # Controllers
│   ├── service/        # Business logic
│   └── entity/         # Entity classes
├── pet/                # Pet management module
├── appointment/        # Appointment management module
│   ├── statemachine/   # State machine
│   └── task/          # Scheduled tasks
├── treatment/          # Treatment management module
├── inventory/          # Inventory management module
│   └── websocket/      # WebSocket warning
├── finance/            # Financial management module
├── AiChat/            # AI chat module
│   ├── rag/           # RAG retrieval
│   ├── memory/        # Conversation memory
│   └── service/       # AI service
└── start/             # Startup module
```

### Development Standards

1. **Code Standards**
   - Follow Alibaba Java Development Manual
   - Use Lombok to simplify code
   - Use UTF-8 encoding uniformly

2. **Naming Conventions**
   - Class names: PascalCase (e.g., `UserService`)
   - Method names: camelCase (e.g., `getUserById`)
   - Constants: UPPER_SNAKE_CASE (e.g., `MAX_SIZE`)

3. **Comment Standards**
   - Classes and interfaces must have comment descriptions
   - Public methods must have comments
   - Complex logic must have inline comments

4. **Exception Handling**
   - Use unified exception handling class `GlobalExceptionHandler`
   - Business exceptions extend `BusinessException`
   - Return unified error codes and messages

### Configuration Instructions

#### AI Configuration

The system uses Zhipu AI GLM-5 model, need to set API key in configuration file:

```yaml
spring:
  ai:
    zhipuai:
      api-key: your_api_key_here
      chat:
        options:
          model: GLM-5
          temperature: 0.7
          max-tokens: 2000
```

#### RAG Configuration

Knowledge base retrieval related configuration:

```yaml
ai:
  rag:
    top-k: 3                    # Number of documents returned by retrieval
    similarity-threshold: 0.7   # Similarity threshold
    max-tokens: 1000           # Maximum token count
```

## Testing Instructions

### Running Tests

```bash
# Run all tests
mvn test

# Run specified module tests
mvn test -pl appointment

# Skip tests
mvn clean package -DskipTests
```

### Test Coverage

Main test coverage:
- Unit tests: Service layer business logic
- Integration tests: Controller layer interface tests
- Concurrency tests: Appointment concurrency scenario tests

## Technical Highlights

1. **RAG Technology Application**: Combining knowledge base with large language models to provide professional pet medical Q&A
2. **Streaming Response**: Using WebFlux to implement real-time streaming output of AI dialogue
3. **State Machine Management**: Appointment process state transition management
4. **Local Lock Mechanism**: High-performance concurrency control based on ReentrantLock, supports auto cleanup and timeout handling
5. **WebSocket**: Real-time inventory warning notifications
6. **RBAC Permission Model**: Fine-grained permission control

## Project Documentation

- **Technical Documentation**: Detailed technical design documents in `docs/` directory
- **API Documentation**: Access through Swagger UI
- **Database Design**: Database design documents in `docs/db/` directory
- **Deployment Documentation**: [DEPLOYMENT.md](DEPLOYMENT.md) detailed deployment guide

## FAQ

### 1. Startup Failure: Database Connection Error

**Problem**: Error on startup `Communications link failure`

**Solution**:
- Check if MySQL service is started
- Confirm database connection configuration is correct
- Check if firewall has port 3306 open

### 2. Redis Connection Failure

**Problem**: Error on startup `Unable to connect to Redis`

**Solution**:
- Check if Redis service is started
- Confirm Redis configuration is correct
- Check if Redis has password set

### 3. AI Dialogue No Response

**Problem**: AI chat interface returns error or no response

**Solution**:
- Check if Zhipu AI API key is configured
- Confirm API key is valid
- Check if network can access Zhipu AI service

### 4. Appointment Concurrency Conflict

**Problem**: Multiple people booking the same time slot simultaneously causes data inconsistency

**Solution**:
- System has implemented local lock mechanism, no additional configuration needed for single-instance deployment
- Multi-instance deployment requires configuring Redisson distributed lock

### 5. WebSocket Connection Failure

**Problem**: Inventory warning WebSocket cannot connect

**Solution**:
- Check if WebSocket path is correct
- Confirm backend WebSocket service is started
- Check if Nginx configuration supports WebSocket proxy

## Performance Optimization Suggestions

### 1. Database Optimization

- Add indexes for commonly queried fields
- Use MyBatis-Plus pagination plugin to avoid full table queries
- Regularly clean up historical data

### 2. Cache Optimization

- Use Redis to cache hot data (such as doctor schedules, medicine information)
- Reasonably set cache expiration time
- Use cache warm-up mechanism

### 3. Concurrency Optimization

- Use asynchronous processing for time-consuming operations (such as AI dialogue)
- Reasonably configure thread pool size
- Use connection pool to manage database connections

### 4. JVM Optimization

Production environment recommended JVM parameters:
```bash
-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

## Changelog

### v1.0.0 (2026-04-08)
- ✨ Initial version release
- ✨ Implement complete hospital management process
- ✨ Integrate AI intelligent assistant module
- ✨ Implement appointment concurrency control mechanism
- ✨ Support Docker containerized deployment

## Contribution Guide

We welcome your contributions!

### Contribution Process

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Code Standards

- Ensure code follows project coding standards
- Add necessary unit tests
- Update relevant documentation
- Ensure all tests pass

### Commit Message Standards

Commit messages should follow this format:
```
<type>(<scope>): <subject>

<body>

<footer>
```

Types (type):
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation update
- `style`: Code format adjustment
- `refactor`: Refactoring
- `test`: Test related
- `chore`: Build/tool related

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contact

- **Project Maintainer**: zjc
- **Email**: zjc@example.com
- **Project Address**: https://github.com/zjc/pet-hospital
- **Issue Tracker**: https://github.com/zjc/pet-hospital/issues

## Acknowledgments

Thanks to the following open source projects and technical support:

- [Spring Boot](https://spring.io/projects/spring-boot) - Application framework
- [MyBatis-Plus](https://baomidou.com/) - ORM framework
- [Spring AI](https://spring.io/projects/spring-ai) - AI integration framework
- [Zhipu AI](https://www.zhipuai.cn/) - Large language model service
- [Redis](https://redis.io/) - Cache service
- [Docker](https://www.docker.com/) - Containerization platform

---

**Note**: This project is a graduation design work aimed at providing digital management solutions for pet hospitals, improving service efficiency and quality. If you have any questions or suggestions, feel free to submit an Issue or Pull Request!