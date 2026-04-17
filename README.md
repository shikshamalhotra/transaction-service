# Transaction Service

A production-ready **Kotlin + Spring Boot 3.3** REST API for managing financial transactions, backed by PostgreSQL with soft-delete support, Flyway migrations, OpenAPI documentation, and full Kubernetes deployment manifests.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 1.9 |
| Framework | Spring Boot 3.3.5 |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA + Hibernate |
| Migrations | Flyway |
| Docs | springdoc-openapi (Swagger UI) |
| Build | Gradle (Kotlin DSL) |
| Testing | JUnit 5, Mockito, Testcontainers |
| Container | Docker, Docker Compose |
| Orchestration | Kubernetes (Minikube) |

## Project Structure

```
src/main/kotlin/com/transactionservice/
├── config/          # OpenAPI configuration
├── controller/      # REST controllers
├── dto/             # Request/Response DTOs
├── entity/          # JPA entities
├── exception/       # Custom exceptions + global handler
├── filter/          # Request logging / MDC filter
├── repository/      # Spring Data repositories
└── service/         # Business logic
```

## Quick Start with Docker Compose

```bash
# Start PostgreSQL + App + pgAdmin
docker compose up --build

# App available at http://localhost:8080
# Swagger UI at  http://localhost:8080/swagger-ui.html
# pgAdmin at     http://localhost:5050 (admin@admin.com / admin)
```

To start only PostgreSQL and pgAdmin (for local development):

```bash
docker compose up postgres pgadmin -d
```

### pgAdmin Setup

1. Open http://localhost:5050
2. Login: `admin@admin.com` / `admin`
3. Right-click **Servers** → **Register** → **Server**
4. **General tab** → Name: `transaction-service`
5. **Connection tab**:
   - Host: `postgres`
   - Port: `5432`
   - Maintenance database: `transactions_db`
   - Username: `postgres`
   - Password: `postgres`
6. Click **Save**
7. Navigate to **Databases → transactions_db → Schemas → public → Tables**
8. Right-click `transactions_db` → **Query Tool** to run SQL queries

## Run Locally (without Docker)

1. Start a PostgreSQL instance on `localhost:5432` with database `transactions_db`:

```bash
docker run -d --name postgres-transaction-local \
  -e POSTGRES_DB=transactions_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine
```

2. Run the app:

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

## Run Tests

Tests use **Testcontainers** — Docker must be running.

```bash
./gradlew test
```

## Access Swagger UI

Once the app is running:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## API Examples

### Create a transaction

```bash
curl -X POST http://localhost:8080/api/v1/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN-100",
    "amount": 250.00,
    "currency": "USD",
    "description": "Office supplies"
  }'
```

### List transactions (paginated, filtered)

```bash
curl "http://localhost:8080/api/v1/transactions?status=PENDING&currency=USD&page=0&size=10"
```

### Get by ID

```bash
curl http://localhost:8080/api/v1/transactions/{id}
```

### Full update (PUT)

```bash
curl -X PUT http://localhost:8080/api/v1/transactions/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "transactionId": "TXN-100",
    "amount": 500.00,
    "currency": "EUR",
    "description": "Updated description",
    "status": "COMPLETED"
  }'
```

### Partial update (PATCH)

```bash
curl -X PATCH http://localhost:8080/api/v1/transactions/{id} \
  -H "Content-Type: application/json" \
  -d '{"status": "FAILED"}'
```

### Soft delete

```bash
curl -X DELETE http://localhost:8080/api/v1/transactions/{id}
```

## Deploy to Minikube

### Prerequisites

- [Minikube](https://minikube.sigs.k8s.io/docs/start/) installed (`brew install minikube`)
- [kubectl](https://kubernetes.io/docs/tasks/tools/) installed (`brew install kubectl`)
- Docker installed and running

### First-time deployment (step-by-step)

```bash
# 1. Start Minikube
minikube start --driver=docker

# 2. Point Docker CLI to Minikube's Docker daemon
eval $(minikube docker-env)

# 3. Build the Docker image inside Minikube
docker build -t transaction-service:latest .

# 4. Deploy all K8s resources
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml

# 5. Wait for pods to be ready (takes ~30 seconds)
kubectl get pods -w
# Press Ctrl+C once all pods show 1/1 Running

# 6. Forward port to access from localhost
kubectl port-forward svc/transaction-service 8080:8080

# 7. App is now available at http://localhost:8080
```

### How it works

```
Your Mac (localhost:8080)
  │
  │  kubectl port-forward (bridges the port)
  │
  ▼
Minikube (K8s cluster running inside Docker)
  ├── Pod: transaction-service (replica 1)  ← Spring Boot app
  ├── Pod: transaction-service (replica 2)  ← Spring Boot app
  └── Pod: postgres                         ← PostgreSQL database
```

- Your app runs **inside Minikube**, not from IntelliJ
- The JAR is baked into the Docker image during `docker build`
- `kubectl port-forward` creates a tunnel from your Mac into the cluster
- If you kill port-forward, the app still runs inside Minikube — you just lose access from localhost

### Redeploy after code changes

When you make changes to your application code, follow these steps to redeploy:

```bash
# 1. Point Docker CLI to Minikube (required in every new terminal)
eval $(minikube docker-env)

# 2. Rebuild the Docker image
docker build -t transaction-service:latest .

# 3. Restart the deployment to pick up the new image
kubectl rollout restart deployment/transaction-service

# 4. Watch pods until new ones are Running
kubectl get pods -w
# Press Ctrl+C once all pods show 1/1 Running

# 5. Re-establish port-forward (if it was stopped)
kubectl port-forward svc/transaction-service 8080:8080
```

**Why `rollout restart`?** Since the image tag is `latest`, Kubernetes doesn't know the image changed. `rollout restart` forces it to recreate the pods with the freshly built image.

### Useful kubectl commands

```bash
# Check pod status
kubectl get pods

# View app logs
kubectl logs -l app=transaction-service --tail=50

# View logs for a specific pod
kubectl logs <pod-name>

# Describe a pod (useful for debugging startup failures)
kubectl describe pod <pod-name>

# Check services
kubectl get svc

# Shell into a running pod
kubectl exec -it <pod-name> -- /bin/sh
```

### Tear down

```bash
# Remove all K8s resources
kubectl delete -f k8s/

# Stop Minikube (preserves cluster state)
minikube stop

# Delete Minikube cluster entirely
minikube delete
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`local`, `docker`, `k8s`) | — |
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `transactions_db` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |

## License

MIT
