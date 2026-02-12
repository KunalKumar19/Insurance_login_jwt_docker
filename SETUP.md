# Setup Guide: Insurance Management System

Follow these steps to configure your environment and run the application.

## 1. Database Setup (MySQL)

You have two options to set up the MySQL database.

### Option A: Using Docker (Recommended)
If you have Docker installed, you don't need to install MySQL manually.
1. Open your terminal in the project root directory.
2. Run:
   ```bash
   docker-compose up -d db
   ```
   *This will start a MySQL container with the database `insurance_auth_db` and password `password`.*

### Option B: Manual Installation
1. Install MySQL Server on your machine.
2. Log in to MySQL (via CLI or Workbench) and create the database:
   ```sql
   CREATE DATABASE insurance_auth_db;
   ```
3. Open `backend/auth-service/src/main/resources/application.yml`.
4. Update the datasource properties if your mysql `username` or `password` is different:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/insurance_auth_db
       username: YOUR_USERNAME
       password: YOUR_PASSWORD
   ```

---

## 2. Running the Backend (Auth Service)

### Prerequisites: Maven
If you see the error `'mvn' is not recognized`, you have two options:

**Option A: Install Maven (Recommended)**
1. Download Maven from [maven.apache.org](https://maven.apache.org/download.cgi).
2. Extract it and add the `bin` folder to your system's **Path** environment variable.

**Option B: Use Maven Wrapper**
1. I have provided a fix script since the wrapper JAR was missing. Run this in the root directory:
   ```powershell
   .\fix_wrapper.ps1
   ```
2. Then, go to the backend folder and run:
   ```powershell
   cd backend/auth-service
   .\mvnw spring-boot:run
   ```

### Execution Steps
1. Open a terminal in the `backend/auth-service` directory.
2. Run the application:
   ```powershell
   mvn spring-boot:run
   ```
   *(or `.\mvnw spring-boot:run` if using the wrapper)*
   *The backend will start on port `8081`.*

--
## 3. Running the Frontend (React)

1. Open a new terminal in the `frontend` directory.
2. Install dependencies (first time only):
   ```bash
   npm install
   ```
3. Start the React development server:
   ```bash
   npm start
   ```
   *The frontend will open in your browser at `http://localhost:3000`.*

---

## 4. Full System Launch (Docker Compose)

To start everything (Database + Backend) in one go:
1. Run:
   ```bash
   mvn clean package -DskipTests
   docker-compose up --build
   ```
   *Note: Frontend is usually run with `npm start` for development.*
