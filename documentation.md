# Project Documentation

## Prerequisites

Required software:

- Java 21
- Node.js 18 or newer
- npm 9 or newer
- Git

Recommended tools:

- IntelliJ IDEA, Eclipse, or VS Code for backend development
- VS Code or WebStorm for frontend development
- Postman, Insomnia, or curl for API testing

The backend uses the Maven wrapper included in `backend/tms-server`, so Maven does not need to be installed separately.

## Installation

1. Open a terminal in the project root.

```bash
cd Transaction-management-system
```

2. Install frontend dependencies.

```bash
cd frontend
npm install
```

3. Return to the project root.

```bash
cd ..
```

4. The backend dependencies are installed automatically when running Maven commands.

```bash
cd backend/tms-server
mvnw.cmd clean install
```

On macOS or Linux:

```bash
cd backend/tms-server
./mvnw clean install
```

## Configuration

### Backend Configuration

Backend configuration file:

```text
backend/tms-server/src/main/resources/application.properties
```

Current configuration:

```properties
spring.application.name=tms-server
csv.file.path=src/main/resources/static/data.csv
app.cors.allowed-origins=http://localhost:4200
logging.level.com.example.transactionapi=INFO
```

Configuration values:

- `spring.application.name`: Spring Boot application name.
- `csv.file.path`: CSV file used for transaction storage.
- `app.cors.allowed-origins`: Frontend origins allowed to call the backend API.
- `logging.level.com.example.transactionapi`: Logging level for the application package.

If the Angular app runs on another port, update:

```properties
app.cors.allowed-origins=http://localhost:4200
```

### Frontend Configuration

Frontend environment files:

```text
frontend/src/environments/environment.ts
frontend/src/environments/environment.prod.ts
```

Current API configuration:

```typescript
export const environment = {
  production: false,
  apiUrl: "http://localhost:8080/api",
};
```

If the backend URL changes, update `apiUrl`.

## Running the Application

Run the backend in one terminal:

```bash
cd backend/tms-server
mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
cd backend/tms-server
./mvnw spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

Run the frontend in another terminal:

```bash
cd frontend
npm start
```

Frontend URL:

```text
http://localhost:4200
```

The Angular app calls the backend at:

```text
http://localhost:8080/api
```

## API Documentation

Base API URL:

```text
http://localhost:8080/api
```

### GET /transactions

Returns all transactions stored by the backend.

Request:

```http
GET http://localhost:8080/api/transactions
```

Success response:

```http
Status: 200 OK
```

Example response body:

```json
[
  {
    "id": 1,
    "transactionDate": "2026-07-13",
    "accountNumber": "1234-5678-9012",
    "accountHolderName": "Jane Doe",
    "amount": 125.5,
    "status": "Settled"
  },
  {
    "id": 2,
    "transactionDate": "2026-07-12",
    "accountNumber": "2222-3333-4444",
    "accountHolderName": "John Smith",
    "amount": 75.0,
    "status": "Pending"
  }
]
```

Possible error response:

```json
{
  "timestamp": "2026-07-13T20:30:00",
  "status": 500,
  "error": "Database Storage Error",
  "message": "The system was unable to read or write data files.",
  "path": "/api/transactions"
}
```

### POST /transactions

Creates a new transaction. The client does not send the status. The backend assigns the status.

Request:

```http
POST http://localhost:8080/api/transactions
Content-Type: application/json
```

Example request body:

```json
{
  "transactionDate": "2026-07-13",
  "accountNumber": "1234-5678-9012",
  "accountHolderName": "Jane Doe",
  "amount": 125.5
}
```

Validation rules:

- `transactionDate` is required.
- `transactionDate` must use `yyyy-MM-dd` format.
- `transactionDate` cannot be in the future.
- `accountNumber` is required.
- `accountNumber` can contain only digits and hyphens.
- `accountNumber` must be 4 to 32 characters.
- `accountHolderName` is required.
- `amount` is required.
- `amount` must be greater than zero.

Success response:

```http
Status: 201 Created
```

Example response body:

```json
{
  "id": 3,
  "transactionDate": "2026-07-13",
  "accountNumber": "1234-5678-9012",
  "accountHolderName": "Jane Doe",
  "amount": 125.5,
  "status": "Failed"
}
```

Validation error response:

```http
Status: 400 Bad Request
```

Example response body:

```json
{
  "timestamp": "2026-07-13T20:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Amount must be greater than zero",
  "path": "/api/transactions"
}
```

Future date error response:

```json
{
  "timestamp": "2026-07-13T20:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Transaction date cannot be in the future.",
  "path": "/api/transactions"
}
```

Invalid date format response:

```json
{
  "timestamp": "2026-07-13T20:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid date format. Expected format is yyyy-MM-dd.",
  "path": "/api/transactions"
}
```

## Testing

### Backend Tests

Run backend tests:

```bash
cd backend/tms-server
mvnw.cmd test
```

On macOS or Linux:

```bash
cd backend/tms-server
./mvnw test
```

Backend tests cover controller behavior, service behavior, validation, and CSV repository behavior.
