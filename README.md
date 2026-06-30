# Smart Banking & Transaction Management System

A full-stack banking application built with Java, Spring Boot, Spring Data JPA, Thymeleaf, and MySQL-ready configuration. The project helps customers and admins manage accounts, beneficiaries, transfers, balances, and transaction history.

## Features

- Customer registration and profile storage
- Account opening with savings and current account types
- Beneficiary registration for secure money transfers
- Fund transfer with balance validation and transaction logging
- Account-wise transaction history view
- Dashboard cards for customers, accounts, beneficiaries, and recent activity
- Seed data for quick demo after startup
- REST APIs for integration with frontend apps
- React frontend available

## Tech Stack

### Backend
- Java 8
- Spring Boot 2.7
- Spring Data JPA
- Thymeleaf
- H2 (default, in-memory) or MySQL
- Maven

### Frontend
- React 19
- Vite
- Axios
- React Router

## Run Locally

### Option 1: Spring Boot + Thymeleaf (Default)
1. Start the backend:
   ```bash
   mvn spring-boot:run
   ```
2. Open `http://localhost:8080` in your browser

### Option 2: Spring Boot + React
1. Start the backend first:
   ```bash
   mvn spring-boot:run
   ```
2. Open a new terminal, go to the React frontend:
   ```bash
   cd smartbank-ui
   npm install
   npm run dev
   ```
3. Open `http://localhost:5173` in your browser

## Database Notes

The project uses H2 in-memory database by default for easier setup. To switch to MySQL, update `src/main/resources/application.properties` with your MySQL URL, username, password, and driver.

Example MySQL settings:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartbank
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
```

## Demo Flow

1. Start the application
2. Review the preloaded customers and accounts
3. Add a new customer
4. Open an account for that customer
5. Save a beneficiary using an existing account number
6. Transfer money and open transaction history

## REST API Endpoints

- `GET /api/customers` - List all customers
- `POST /api/customers` - Create new customer
- `GET /api/accounts` - List all accounts
- `POST /api/accounts` - Create new account
- `POST /api/accounts/deposit` - Deposit funds
- `POST /api/accounts/withdraw` - Withdraw funds
- `POST /api/accounts/transfer` - Transfer funds
- `GET /api/transactions` - List all transactions
- `GET /api/transactions/history/{accountNumber}` - Get transaction history for account

