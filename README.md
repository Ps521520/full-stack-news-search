# News Search Application (React + Spring Boot)

This project is a **full-stack news search application** that allows users to search for news articles from **The Guardian** and **The New York Times**, with support for pagination, offline mode, and aggregation of results without duplicates.

The application consists of:
- **Frontend**: React + Vite (Node 20) (Lightweight)
- **Backend**: Spring Boot (Java 17, Maven)

Both services are packaged and run together using **Docker Compose**.

---

## 🚀 Quick Start with Docker

You can run the **frontend** and **backend** together in a single command using the provided `docker-compose.yml` file.

### **Steps to Run**
1. Make sure you have:
    - **Docker** installed ([Install Docker](https://docs.docker.com/get-docker/))
    - **Docker Compose** installed ([Install Docker Compose](https://docs.docker.com/compose/install/))
2. In current directory run below command and wait for build to be completed and that's it:
   ```bash
   docker-compose up
   ```
3. Check logs are fine, if Yes, Open your browser and visit:
   http://localhost:3000

4. The frontend will communicate with the backend automatically.

### The docker-compose.yml already contains all required API keys and configuration for local usage:

- NYT_API_KEY → New York Times API key

- GUARDIAN_API_KEY → The Guardian API key

- MASTER_KEY → Key for encrypting sensitive data

- FRONTEND_URL → Allowed CORS origin for backend

- GUARDIAN_URL → Guardian api url

- NYT_URL → NYT api url

##### No manual .env setup is required for local Docker runs.

### Ports
> Frontend (React + Vite) → Runs on port 3000

> Backend (Spring Boot) → Runs on port 8080

## Sample UI Screenshot
![img_4.png](img_4.png)
![img.png](img.png)

## High Level Architecture
![img_1.png](img_1.png)
