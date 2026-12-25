# QueueLess Backend

REST API for queue and appointment management. Customers book a token for a service, staff call the next one, and admins manage services and staff.

**Stack:** Java 21, Spring Boot 3.5, Spring Security with JWT, Spring Data JPA, MySQL 8, Maven.

## Features
- Role-based access for admins, staff and customers
- Daily token queue for each service, starting at 1
- Booking up to 30 days ahead, with one open token per service per day
- Token flow: `WAITING` → `CALLED` → `COMPLETED` or `NO_SHOW` (only waiting tokens can be cancelled)

## Getting started
You need JDK 21, Maven (or Eclipse/IntelliJ with Maven support) and a running MySQL 8 server.

### 1. Set environment variables

| Variable | Required | Default |
|---|---|---|
| `DB_PASSWORD` | yes | |
| `JWT_SECRET` (32+ random characters) | yes | |
| `ADMIN_PASSWORD` | yes | |
| `STAFF_PASSWORD` | yes | |
| `DB_USER` | no | `root` |
| `DB_URL` | no | local `queueless` database |
| `ADMIN_EMAIL` | no | `admin@queueless.com` |
| `STAFF_EMAIL` | no | `staff@queueless.com` |
| `PORT` | no | `8008` |
| `CORS_ORIGINS` | no | `http://localhost:5173` |
| `APP_TIMEZONE` | no | `Asia/Kolkata` |

Admin and staff passwords are applied only when those accounts are first created.

### 2. Run

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8008`. The database, tables and sample services are created automatically.

In Eclipse: **File → Import → Maven → Existing Maven Projects**, set the variables under **Run Configurations → Environment**, then run `QueueLessApplication`.

## API
Send the token from login as `Authorization: Bearer <token>`.

| Method | URL | Access |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Anyone |
| GET | `/api/services` | Logged in |
| POST | `/api/services` | Admin |
| PUT, DELETE | `/api/services/{id}` | Admin |
| POST | `/api/appointments` | Customer |
| GET | `/api/appointments/my` | Customer |
| PUT | `/api/appointments/{id}/cancel` | Customer |
| GET | `/api/queue/{serviceId}` | Staff, Admin |
| POST | `/api/queue/{serviceId}/next` | Staff, Admin |
| PUT | `/api/queue/appointments/{id}/status` | Staff, Admin |
| GET | `/api/admin/customers`, `/api/admin/appointments`, `/api/admin/staff` | Admin |
| POST | `/api/admin/staff` | Admin |
| PUT | `/api/admin/staff/{id}/active` | Admin |

## Tests
```bash
mvn test
```
