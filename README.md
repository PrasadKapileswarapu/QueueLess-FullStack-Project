# QueueLess – Smart Queue & Appointment Management

A full-stack web app where customers book a token for a service, staff call the queue, and admins manage services and staff.

## Features
- **Customers:** register, book a token up to 30 days ahead, see their queue position and estimated wait, and cancel while waiting
- **Staff:** call the next token and mark it completed or no-show
- **Admins:** manage services and staff accounts, view customers and appointments, and run the queue
- Lists refresh every 5 seconds
- JWT login with role-based access

## Tech stack
| Layer | Technology |
|---|---|
| Frontend | React 18, Vite 6 |
| Backend | Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA |
| Database | MySQL 8 |

## Project structure
```
QueueLess/
├── backend/    Spring Boot REST API
├── frontend/   React app
└── README.md
```

## Getting started
You need JDK 21, Maven, Node.js 18 or newer and a running MySQL 8 server.

### 1. Backend
Set these environment variables:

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

Then run:

```bash
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8008`. The database, tables and sample services are created automatically.

In Eclipse, import `backend` as an existing Maven project, set the variables under **Run Configurations → Environment**, and run `QueueLessApplication`.

### 2. Frontend
In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. In development, Vite forwards `/api` requests to the backend on port 8008.

### 3. Sign in
| Role | Email | Password |
|---|---|---|
| Admin | `admin@queueless.com` | your `ADMIN_PASSWORD` |
| Staff | `staff@queueless.com` | your `STAFF_PASSWORD` |
| Customer | Register on the login page | |

Use separate browser profiles to be signed in with different roles at once.

## Queue rules
- Each service has its own queue, and tokens start at 1 every day.
- A customer can hold one open token per service per day.
- One token per service is served at a time.
- Status flow: `WAITING` → `CALLED` → `COMPLETED` or `NO_SHOW`. Only waiting tokens can be cancelled.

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
cd backend
mvn test
```

## Deployment
1. Create a hosted MySQL database.
2. Deploy `backend` using its Dockerfile. Set the backend variables above, including `DB_URL`, `DB_USER` and `CORS_ORIGINS` (your frontend URL, no trailing slash).
3. Deploy `frontend` as a static site with build command `npm run build` and output folder `dist`. Set `VITE_API_URL` to your backend URL (no trailing slash).
