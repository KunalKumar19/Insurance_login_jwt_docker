# ☁️ AWS EC2 Deployment Guide - Docker & Docker Compose

This guide provides step-by-step instructions to deploy your **Insurance Management System** on an AWS EC2 instance.

---

## 1. 🏗️ AWS EC2 Instance Setup

### Step 1: Launch Instance
- **AMI**: Amazon Linux 2023 or Ubuntu 22.04 LTS.
- **Instance Type**: `t2.micro` (Free Tier) or `t3.small` (Recommended for smoother builds).
- **Key Pair**: Create or select an existing `.pem` key.

### Step 2: Configure Security Groups (Firewall)
You MUST add these **Inbound Rules** to allow traffic:

| Port Range | Protocol | Source | Description |
| :--- | :--- | :--- | :--- |
| `22` | TCP | `My IP` | SSH Access (for you only) |
| `80` | TCP | `0.0.0.0/0` | Frontend (Web access) |
| `8081` | TCP | `0.0.0.0/0` | Auth Service API Access |
| `3306` | TCP | `0.0.0.0/0` | MySQL (Optional - only if remote DB access needed) |

---

## 2. 🛠️ VM Environment Setup
Once you connect via SSH (`ssh -i key.pem ec2-user@your-ip`), run these commands:

### Step 1: Install Docker
```bash
# Update system
sudo dnf update -y

# Install Docker
sudo dnf install docker -y
sudo systemctl start docker
sudo systemctl enable docker

# Allow your user to run Docker without sudo
sudo usermod -aG docker $USER
newgrp docker
```

### Step 2: Install Docker Compose
```bash
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

---

## 3. 🚀 Deploying the Application

### Step 2: Configure Environment
Before building on AWS, you must update the API URL to point to your **AWS Public IP**.

1. Open `docker-compose.yml`:
```yaml
  frontend:
    build: 
      context: ./frontend
      args:
        - REACT_APP_API_URL=http://<YOUR_AWS_IP>:8081/api
```

### Step 3: Run Orchestration
Navigate to the project root and run:
```bash
docker-compose up -d --build
```

### 📊 Expected Output:
```text
[+] Building 124.5s (24/24) FINISHED
[+] Running 4/4
 ⠿ Network insurance_default        Created
 ⠿ Container insurance_db           Started
 ⠿ Container auth-service           Started
 ⠿ Container insurance-frontend      Started
```

---

## 4. ✅ Verification

### Check Containers
Run `docker ps`. You should see 3 containers running.

### Verify Logs
```bash
docker logs -f auth-service
```
**Expected Output**: You should see the Spring Boot logo and `Seeded 5 Admin accounts.` message.

### Access Application
Open your browser and go to your **AWS Public IPv4 Address**.
- **Frontend**: `http://<YOUR_AWS_IP>`
- **API (Postman)**: `http://<YOUR_AWS_IP>:8081/api/auth/login`

---

## ⚠️ Important Note for Frontend
In `frontend/src/services/api.js`, you must change `localhost` to your **AWS Public IP** before building the Docker image:

```javascript
const api = axios.create({
  baseURL: 'http://<YOUR_AWS_IP_HERE>:8081/api',
});
```
