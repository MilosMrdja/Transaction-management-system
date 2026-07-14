# Transaction Management System

Transaction Management System is a full-stack application for viewing and recording account transactions.

The backend is a Spring Boot REST API that stores transaction data in a CSV file. The frontend is an Angular application that lets users list transactions, add new transactions, view backend validation errors, sort table data, and paginate records.

## Features

- View all transactions from the backend
- Add a new transaction
- Backend and frontend validation
- User-readable backend error messages
- Success message after creating a transaction
- Sort by transaction date, account holder name, and amount
- Paginate transactions with 10 records per page
- CSV-based persistence

## Prerequisites

Install the following software before running the project:

- Java 21
- Node.js 18 or newer
- npm 9 or newer
- Git

The backend includes the Maven wrapper, so a separate Maven installation is not required.

## Project Structure

```text
Transaction-management-system/
  backend/
    tms-server/
      src/main/java/
      src/main/resources/application.properties
      mvnw.cmd
      pom.xml
  frontend/
    src/
    package.json
    angular.json
  README.md
  documentation.md
```

## Setup

Clone or open the project, then install frontend dependencies.

```bash
cd frontend
npm install
```

The backend dependencies are downloaded automatically the first time you run the Maven wrapper.

## Configuration

Backend configuration is stored in:

```text
backend/tms-server/src/main/resources/application.properties
```

Current backend settings:

```properties
spring.application.name=tms-server
csv.file.path=src/main/resources/static/data.csv
app.cors.allowed-origins=http://localhost:4200
logging.level.com.example.transactionapi=INFO
```

Frontend API configuration is stored in:

```text
frontend/src/environments/environment.ts
frontend/src/environments/environment.prod.ts
```

Current frontend API URL:

```typescript
apiUrl: 'http://localhost:8080/api'
```

If the backend port or host changes, update the Angular environment files.

## Running the Application

Start the backend from the backend project folder:

```bash
cd backend/tms-server
mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
cd backend/tms-server
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

Start the frontend in a second terminal:

```bash
cd frontend
npm start
```

The frontend runs at:

```text
http://localhost:4200
```

## Build Commands

Build the backend:

```bash
cd backend/tms-server
mvnw.cmd clean package
```

Build the frontend:

```bash
cd frontend
npm run build
```

## API Overview

Base URL:

```text
http://localhost:8080/api
```

### Get All Transactions

```http
GET /transactions
```

Example response:

```json
[
  {
    "id": 1,
    "transactionDate": "2026-07-13",
    "accountNumber": "1234-5678-9012",
    "accountHolderName": "Jane Doe",
    "amount": 125.50,
    "status": "Settled"
  }
]
```

### Create Transaction

```http
POST /transactions
Content-Type: application/json
```

Example request:

```json
{
  "transactionDate": "2026-07-13",
  "accountNumber": "1234-5678-9012",
  "accountHolderName": "Jane Doe",
  "amount": 125.50
}
```

Example response:

```json
{
  "id": 2,
  "transactionDate": "2026-07-13",
  "accountNumber": "1234-5678-9012",
  "accountHolderName": "Jane Doe",
  "amount": 125.50,
  "status": "Pending"
}
```

## Testing

Run backend tests:

```bash
cd backend/tms-server
mvnw.cmd test
```

Run frontend tests:

```bash
cd frontend
npm test
```

Manual test flow:

1. Start the backend.
2. Start the frontend.
3. Open `http://localhost:4200`.
4. Verify transactions load.
5. Add a valid transaction.
6. Confirm the success message appears.
7. Try invalid data and confirm validation messages appear.
8. Sort by date, account holder name, and amount.
9. Add or load more than 10 records and confirm pagination works.
