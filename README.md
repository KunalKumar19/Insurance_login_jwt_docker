# Insurance Management System - Auth Service

This is the Authentication Service for the Insurance Management System.

## Tech Stack
- **Backend**: Java 17, Spring Boot 3.2.0
- **Security**: Spring Security, JWT
- **Database**: MySQL
- **Frontend**: React.js
- **Build Tool**: Maven
- **Deployment**: Docker

## Prerequisites
- JDK 17
- MySQL Server
- Node.js & npm

## Backend Setup
1. Create database: `insurance_auth_db`
2. Update `application.yml` with your MySQL credentials.
3. Run with: `mvn spring-boot:run`

## Frontend Setup
1. Navigate to `frontend` directory.
2. Run: `npm install`
3. Run: `npm start`

## APIs
- `POST /api/auth/register`: Register a new user.
- `POST /api/auth/login`: Login and receive JWT token.

## Docker Setup
Run `docker-compose up --build` to start all services.
