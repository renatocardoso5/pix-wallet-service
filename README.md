# Project Pix Service

## Table of Contents
- Description
- Technologies Used
- Setup
- Development
- Tests
- Running the Application with Docker
- Dependencies

## Description

This project is a Pix Wallet microservice that supports deposits, withdrawals and Pix transfers with idempotency, ledger-based accounting and webhook processing.

It was built to demonstrate how to safely handle financial transactions under concurrency, retries and duplicated events.

## Technologies Used
- Java 21
- Spring Boot 3.0.0
- Kotlin
- Gradle

## Setup

### Prerequisites
- Java 21
- Docker + Docker Compose

1. Clone the repository:
   ```bash
   git clone https://github.com/renatocardoso5/pix-wallet-service.git
   cd enterprise

2. Start infrastructure (PostgreSQL)
    ```bash
   docker compose up -d
      
3. Build the project
   - Install the project dependencies and build it:
    ```bash
   ./gradlew clean build
   
4. Run the application:
   ```bash
   ./gradlew bootRun

### API

The API will be available at:

http://localhost:8080

### Notes

- Database schema is managed by Liquibase and is applied automatically on startup.
- To stop the infrastructure, run:
  ```bash
  docker compose down

### Quick Test (Pix Flow)

The following commands execute a full Pix flow from deposit to Pix confirmation.

Replace `WALLET_A` and `WALLET_B` with valid wallet UUIDs.

---

#### 0) Create wallets
```bash
curl -X POST http://localhost:8080/wallets \
  -H "Content-Type: application/json" \
  -H "X-User-Id: user_a" \
  -d '{}'
```
Response:
```bash
{
"endToEndId": "E123...",
"status": "PENDING"
}
```

#### 1) Deposit money into the source wallet

```bash
curl -X POST http://localhost:8080/wallets/WALLET_A/deposit \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: dep-1" \
  -d '{
    "walletId": "063bde4e-66db-456f-bf3f-3f0224c83a09",
    "amountCents": 8000
  }'
```

#### 2) Create a Pix transfer
```bash
curl -X POST http://localhost:8080/pix/transfers \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: pix-1" \
  -d '{
    "fromWalletId": "WALLET_A",
    "toPixKeyType": "CPF",
    "toPixKey": "12345678900",
    "amountCents": 5000
  }'
```
Response:
```bash
{
"endToEndId": "E123...",
"status": "PENDING"
}
```

#### 3) Simulate Pix webhook (CONFIRMED)
```bash
curl -X POST http://localhost:8080/pix/webhook \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-1",
    "endToEndId": "E123...",
    "eventType": "CONFIRMED",
    "occurredAt": "2026-01-12T23:40:00"
  }'
```

#### 4) Check wallet balance
```bash
curl http://localhost:8080/wallets/WALLET_B
```

### Project Structure
- This project follows Clean Architecture with Hexagonal (Ports & Adapters) principles.  
  The financial domain (wallet, ledger, Pix, idempotency) is fully isolated from frameworks, databases and HTTP.:
    ```
    src/main/java/org.com.br.enterprise.pixwallet
    ├── domain                         # Pure business rules (no Spring, no JPA)
    │   ├── model                      # Wallet, WalletBalance, LedgerEntry, PixTransfer, PixEvent, Money, etc
    │   └── port
    │       ├── repository            # WalletRepository, LedgerRepository, PixTransferRepository, etc
    │       └── service               # PixStateMachine, IdGeneratorPort, ClockPort
    │
    ├── application
    │   ├── usecase                    # Application orchestration
    │   │   ├── DepositUseCase
    │   │   ├── WithdrawUseCase
    │   │   ├── CreatePixTransferUseCase
    │   │   └── ProcessPixWebhookEventUseCase
    │   │
    │   ├── dto                        # Command and Result objects
    │   └── exception                  # Business exceptions (InsufficientFunds, Validation, NotFound, etc)
    │
    ├── interfaces                     # Inbound adapters (HTTP)
    │   └── rest
    │       ├── controller             # PixKeyController, PixTransferController, PixWebhookController, WalletController
    │       ├── dto                    # REST request / response DTOs
    │       ├── mapper                 # Mapping between REST DTOs and application commands
    │       └── error                  # RFC-7807 error handling (ApiProblem, GlobalExceptionHandler)
    │
    ├── infrastructure                # Outbound adapters
    │   ├── persistence                # JPA entities and Spring Data repositories
    │   ├── logging                    # FinancialLogger and audit logs
    │   ├── observability              # Tracing and correlation
    │   ├── id                         # ID and EndToEndId generation
    │   └── time                       # Clock implementation
    │
    └── WalletApplication.java         # Spring Boot entry point
    
    src/main/resources
    ├── application.yml
    ├── logback-spring.xml
    └── db/changelog                   # Liquibase migrations                            # Project documentation
    ```
### Branches
- `main`: Main branch of the project
- `develop`: Development branch
- `feature/*`: Branches for new features
- `bugfix/*`: Branches for bug fixes
- `hotfix/*`: Branches for critical bug fixes
- `release/*`: Branches for deployment preparation

### Commits
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation
- `style`: Code formatting
- `refactor`: Code refactoring
- `test`: Adding tests

#### Example commit message:
```
feat: Add new functionality
```

## Testes
- To run the tests, execute the command:
    ```bash
    ./gradlew test

## Running the Application with Docker

### Prerequisites
- Docker installed on your machine

### Steps

1. **Build the Docker image**:
   Navigate to the directory where the `Dockerfile` is located and run the command:
   ```sh
   docker build -t enterprise-app .
   
2. **Build the Docker image**
   ```sh
   docker build -t enterprise-app .

3. **Run the Docker container**
   ```sh
   docker run -p 8080:8080 enterprise-app

### Dependencies
Make sure the following dependencies are configured in your `build.gradle`:
```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.boot:spring-boot-starter-oauth2-resource-server'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
}

