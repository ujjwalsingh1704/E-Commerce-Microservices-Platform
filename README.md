# Spring Boot Microservices with Docker & Kubernetes

A production-style microservices application built with **Spring Boot** and the **Spring Cloud** ecosystem. This project demonstrates how multiple independent services communicate through service discovery, centralized configuration, an API Gateway, and REST-based inter-service communication. The entire application is containerized using Docker and can be deployed locally or on a Kubernetes cluster.

The project follows common microservices design principles such as loose coupling, service discovery, centralized configuration management, fault tolerance, and independent deployment. It serves as a practical reference for learning modern backend architecture and cloud-native application development.

---

## Architecture

```text
                              Client
                                 │
                                 ▼
                     ┌────────────────────┐
                     │    API Gateway     │
                     │      :8080         │
                     └─────────┬──────────┘
                               │
      ┌────────────────────────┼────────────────────────┐
      │                        │                        │
      ▼                        ▼                        ▼
┌───────────────┐      ┌───────────────┐      ┌─────────────────┐
│ Product       │      │ Order         │─────▶│ Inventory       │
│ Service       │      │ Service       │Feign │ Service         │
│ :8081         │      │ :8082         │      │ :8083           │
└───────────────┘      └───────────────┘      └─────────────────┘
        │
        │
        ▼
┌────────────────────┐
│   Eureka Server    │
│       :8761        │
└────────────────────┘
        ▲
        │
┌────────────────────┐
│   Config Server    │
│       :8888        │
└────────────────────┘
```

---

## Project Overview

The application consists of six independent Spring Boot services that work together to form a complete microservices ecosystem.

### API Gateway

Acts as the single entry point for all client requests. Instead of communicating directly with backend services, clients interact only with the gateway, which routes requests to the appropriate service using service discovery.

### Eureka Server

Provides service discovery by maintaining a registry of all running services. Every microservice registers itself with Eureka, allowing services to communicate using service names instead of hardcoded URLs.

### Config Server

Centralizes configuration management by serving configuration files from the `config-repo` directory. This enables services to load their configuration from a single source without embedding environment-specific settings.

### Product Service

Manages the product catalog by providing REST APIs for creating, retrieving, updating, and deleting products. Product information is stored in an H2 in-memory database.

### Inventory Service

Maintains inventory information for products and exposes an internal API used by the Order Service to verify stock availability before an order is processed.

### Order Service

Processes customer orders by communicating with the Inventory Service through OpenFeign. It uses Resilience4j Circuit Breaker and Retry to improve reliability when dependent services become unavailable.

---

## Features

* Spring Boot 3.x Microservices
* Spring Cloud Gateway
* Netflix Eureka Service Discovery
* Spring Cloud Config Server
* OpenFeign for inter-service communication
* Resilience4j Circuit Breaker and Retry
* Spring Data JPA
* H2 Database
* Docker support for every service
* Docker Compose orchestration
* Kubernetes deployment manifests
* Independent service deployment
* Centralized configuration management
* RESTful APIs

---

## Technology Stack

| Technology           | Version  |
| -------------------- | -------- |
| Java                 | 17       |
| Spring Boot          | 3.2.5    |
| Spring Cloud         | 2023.0.1 |
| Spring Cloud Gateway | Latest   |
| Netflix Eureka       | Latest   |
| Spring Cloud Config  | Latest   |
| OpenFeign            | Latest   |
| Resilience4j         | Latest   |
| Spring Data JPA      | Latest   |
| H2 Database          | Latest   |
| Maven                | 3.9+     |
| Docker               | Latest   |
| Kubernetes           | Latest   |

---

## Project Structure

```text
microservices-project/
│
├── api-gateway/
├── config-server/
├── config-repo/
├── eureka-server/
├── inventory-service/
├── order-service/
├── product-service/
│
├── docker-compose.yml
├── pom.xml
├── README.md
│
└── k8s/
    ├── namespace.yaml
    ├── api-gateway.yaml
    ├── config-server.yaml
    ├── eureka-server.yaml
    ├── inventory-service.yaml
    ├── order-service.yaml
    └── product-service.yaml
```

---

## Prerequisites

Before running the project, make sure the following software is installed:

* Java 17
* Maven 3.9+
* Docker Desktop
* Kubernetes
* Minikube
* kubectl

---

## Running the Application

### Run Locally

Start each service in the following order:

1. Eureka Server
2. Config Server
3. Product Service
4. Inventory Service
5. Order Service
6. API Gateway

```bash
mvn spring-boot:run
```

Once all services are running, open:

```
http://localhost:8761
```

to verify that every service has successfully registered with Eureka.

---

## Running with Docker

Build and start every service using Docker Compose.

```bash
docker compose up --build
```

---

## Deploying to Kubernetes

Create the namespace:

```bash
kubectl apply -f k8s/namespace.yaml
```

Deploy all resources:

```bash
kubectl apply -f k8s/
```

Verify the deployment:

```bash
kubectl get deployments -n microservices
kubectl get pods -n microservices
kubectl get services -n microservices
```

Watch pod status in real time:

```bash
kubectl get pods -n microservices -w
```

---

## API Endpoints

| Service           | Endpoint         |
| ----------------- | ---------------- |
| Product Service   | `/api/products`  |
| Inventory Service | `/api/inventory` |
| Order Service     | `/api/orders`    |

---

## Future Enhancements

* PostgreSQL or MySQL integration
* Apache Kafka for asynchronous messaging
* Distributed tracing with Zipkin
* Monitoring using Prometheus and Grafana
* Centralized logging with the ELK Stack
* CI/CD using Jenkins or GitHub Actions
* Helm charts for Kubernetes deployments
* Deployment to AWS, Azure, or Google Cloud
