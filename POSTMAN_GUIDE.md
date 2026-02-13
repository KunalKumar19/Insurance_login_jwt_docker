# Postman API Verification Guide - Insurance Auth Service

This document provides step-by-step instructions to verify the **Insurance Management System Auth Service** using Postman.

---

## 🚀 Prerequisites
1.  **MySQL** must be running (locally or via Docker).
2.  **Backend** must be running:
    ```powershell
    # In backend/auth-service
    .\mvnw spring-boot:run
    ```

---

## 1. Login as Seeded Admin
I have pre-loaded 5 Admin accounts into the system. All accounts use the password: **`admin123`**.

| Admin | Email | Password |
| :--- | :--- | :--- |
| Admin 1 | `admin1@insurance.com` | `admin123` |
| Admin 2 | `admin2@insurance.com` | `admin123` |
| Admin 3 | `admin3@insurance.com` | `admin123` |
| Admin 4 | `admin4@insurance.com` | `admin123` |
| Admin 5 | `admin5@insurance.com` | `admin123` |

### Test Login Request
- **Method**: `POST`
- **URL**: `http://localhost:8081/api/auth/login`
- **Headers**: `Content-Type: application/json`
- **Body (Raw JSON)**:
```json
{
  "email": "admin1@insurance.com",
  "password": "admin123"
}
```

### ✅ Expected Output (200 OK)
```json
{
    "token": "eyJhbG... (a long JWT string)",
    "userId": 1,
    "role": "ADMIN",
    "message": "Login successful"
}
```

---

## 2. Register a New Customer
Users can register as `CUSTOMER` or `SURVEYOR`.

- **Method**: `POST`
- **URL**: `http://localhost:8081/api/auth/register`
- **Headers**: `Content-Type: application/json`
- **Body (Raw JSON)**:
```json
{
  "name": "Jane Doe",
  "email": "jane.doe@example.com",
  "password": "password123",
  "role": "CUSTOMER"
}
```

### ✅ Expected Output (200 OK)
```json
{
    "message": "User registered successfully"
}
```

---

## 3. Verify Admin Protection (Expected Failure)
Direct registration for the `ADMIN` role is strictly disabled.

- **Method**: `POST`
- **URL**: `http://localhost:8081/api/auth/register`
- **Headers**: `Content-Type: application/json`
- **Body (Raw JSON)**:
```json
{
  "name": "Hacker",
  "email": "hacker@evil.com",
  "password": "password123",
  "role": "ADMIN"
}
```

### ❌ Expected Output (400 Bad Request)
```json
{
    "message": "Direct admin registration not allowed"
}
```

---

## 4. Login with New Account & Verify JWT
- **Method**: `POST`
- **URL**: `http://localhost:8081/api/auth/login`
- **Body (Raw JSON)**:
```json
{
  "email": "jane.doe@example.com",
  "password": "password123"
}
```

### How to use the Token:
1.  **Copy** the `token` string from the response.
2.  In Postman, create a new request to any protected endpoint (if implemented).
3.  Go to the **Authorization** tab.
4.  Select **Type**: `Bearer Token`.
5.  **Paste** the token.

---

## 5. How to Verify JWT Claims (Manual Check)
To see exactly what data is stored inside your token:
1.  **Copy** the `token` from your Login response.
2.  Go to [jwt.io](https://jwt.io).
3.  Paste the token into the **Encoded** box on the left.
4.  Look at the **Payload: Data** box on the right. You will see:
    - `sub`: Your email.
    - `role`: Your user role (e.g., `ADMIN`, `CUSTOMER`).
    - `userId`: Your unique database ID.
    - `iat`: When it was created.
    - `exp`: When it will expire.

---

## 7. Verify Protected Endpoint
I have created a dedicated endpoint to test if your token is working. **This endpoint will fail with 401 Unauthorized if you don't provide a valid token.**

- **Method**: `GET`
- **URL**: `http://localhost:8081/api/test/user`
- **Steps**:
    1.  Go to the **Authorization** tab in Postman.
    2.  Select **Type**: `Bearer Token`.
    3.  **Paste** the token you got from login.
    4.  Click **Send**.

### ✅ Expected Output (200 OK)
```json
{
    "username": "admin1@insurance.com",
    "authorities": [
        {
            "authority": "ROLE_ADMIN"
        }
    ],
    "message": "You have successfully accessed a protected endpoint!"
}
```

---

## 6. How the Frontend Handles the Token
In our React application, you don't need to manually copy the token. The code handles it automatically:

### Step 1: Saving on Login
When you log in, the token is saved in your browser's **Local Storage**.
- **File**: `frontend/src/services/authService.js`
- **Logic**: `localStorage.setItem('user', JSON.stringify(response.data))`

### Step 2: Sending with Requests
Every time the frontend calls a "protected" API, it attaches the token to the header automatically using an **Axios Interceptor**.
- **File**: `frontend/src/services/api.js`
- **Header format**: `Authorization: Bearer <your_token_here>`

---

## 🎯 Verification Checklist
- [ ] Login returns a `200 OK` and a `token`.
- [ ] Token pasted into [jwt.io](https://jwt.io) shows the correct `role`.
- [ ] After login, `Local Storage` in browser contains the `user` object.
- [ ] Registration as `ADMIN` returns `400 Bad Request`.
