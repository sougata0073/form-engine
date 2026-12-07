# Form Engine

A scalable, microservices-based Google Forms clone that allows users to create dynamic forms, collect responses, and analyze submissions through precomputed response summaries.

## 🚀 Getting Started

Follow the steps below to set up and run the application locally.

### Prerequisites

Make sure the following tools are installed on your system:

- **Java** – Required to run the backend services.
- **Apache Maven** – Required to build the Java applications.
- **Docker** – Required to build and run the application containers.
- **Docker Compose** – Required to orchestrate the application services.

Ensure Docker is running before proceeding.

### 1. Build the Backend Docker Images

Navigate to the backend directory:

```bash
cd form-engine-backend
```

Run the Docker build script to build the required backend images:

```bash
./docker-compose-build.sh
```

This script prepares the backend Docker images required to run the application.

### 2. Start the Application

After the backend images have been built successfully, return to the project root directory:

```bash
cd ..
```

Start the application using Docker Compose:

```bash
docker compose up
```

Docker Compose will start the application services and their dependencies.

Wait until the services have finished starting up.

### 3. Access the Application

Once the client has started successfully, open the following URL in your browser:

**[http://localhost:4200](http://localhost:4200)**

You can now access the Form Engine application and start creating and managing forms.

---

## 🛠️ Technology Stack

- **Backend:** Java, Spring Boot, Spring Cloud
- **Frontend:** Angular
- **Databases:** PostgreSQL, Apache Cassandra
- **Caching & Messaging:** Redis
- **Containerization:** Docker, Docker Compose
