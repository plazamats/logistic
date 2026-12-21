# LOGISTIQ

LOGISTIQ brings fleet and delivery work into one place. Use it to manage vehicles and drivers, create shipments, plan routes, follow deliveries, and keep up with maintenance and expenses.

## What’s inside

- Fleet and driver records, including vehicle and licence expiry dates
- Shipment creation, dispatch, status history, and tracking numbers
- Map-based tracking and road route estimates using OpenStreetMap and OSRM
- Maintenance schedules and expense approvals
- Team invitations, roles, and organisation settings
- Uploads for vehicle documents, expense receipts, and delivery proofs
- Dashboard reports, notifications, and an audit history

## Tech stack

- **Frontend:** React 18, TypeScript, Vite, Tailwind CSS, TanStack Query
- **Backend:** Java 21, Spring Boot 3, Spring Security, REST, WebSockets
- **Data and services:** PostgreSQL, Flyway, Redis, RabbitMQ
- **Local environment:** Docker Compose and Nginx

## Run it locally

Copy the sample environment file and create a JWT key:

```bash
cp .env.example .env
openssl rand -base64 48
```

Paste the generated key into `JWT_SECRET` in `.env`, then start the stack:

```bash
docker compose up --build -d
```

Open these local services:

| Service | Address |
| --- | --- |
| LOGISTIQ | http://localhost |
| API docs | http://localhost/swagger-ui.html |
| Health check | http://localhost/actuator/health |
| RabbitMQ management | http://localhost:15672 |
| Mail inbox for reset and invitation links | http://localhost:8025 |

## Demo accounts

The dev profile adds these accounts when the database is empty:

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@logistiq.co.za` | `LogistiqDev!2026` |
| Fleet manager | `fleet@logistiq.co.za` | `LogistiqDev!2026` |
| Dispatcher | `dispatch@logistiq.co.za` | `LogistiqDev!2026` |

## Run the checks

Backend tests include a PostgreSQL migration check using Testcontainers, so Docker needs to be running.

```bash
cd backend
mvn test
```

In another terminal, run the frontend checks:

```bash
cd frontend
npm ci
npm test
npm run build
```

GitHub Actions runs both sets of checks when changes are pushed to `main` or opened as a pull request.

## A few details

- Password reset and team invitation emails go to Mailpit in the Compose setup. Open its inbox at `http://localhost:8025` to follow the link.
- Route Planning looks up addresses with OpenStreetMap Nominatim and gets driving estimates from the OSRM endpoint in `OSRM_BASE_URL`.
- Uploads support PDF, JPEG, PNG, and WebP files up to 10 MB. File metadata is kept in PostgreSQL and file contents are stored in the directory set by `UPLOAD_DIR`.
- Set `TRACKING_SIMULATION_ENABLED=true` to see clearly labelled sample GPS updates along the South African N1 route.
- Currency defaults to ZAR.

## Project layout

```text
backend/                 Spring Boot API and WebSocket services
  src/main/resources/    Application settings and Flyway migrations
  src/test/              Unit and PostgreSQL integration tests
frontend/                React application
docs/                    Database diagram and project notes
infrastructure/nginx/    Nginx configuration
docker-compose.yml       Local services
.env.example             Environment variable template
```
