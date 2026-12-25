# QueueLess – Smart Queue & Appointment Management

> This is the frontend zip. The unzipped folder is `frontend`, so skip `cd frontend` below.

Spring Boot 3 (Java 17+), MySQL, Spring Security + JWT, React (Vite).

## Run it
Needs: JDK 17 or newer, Maven (or Eclipse/IntelliJ), Node 18+, MySQL 8.

**1. Backend** (port 8080). Put your MySQL password in
`backend/src/main/resources/application.properties` (default `root` / `root`). The database is created automatically.

    cd backend
    mvn spring-boot:run

No MySQL yet? `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

Eclipse: File > Import > Maven > Existing Maven Projects > choose `backend`,
then run `QueueLessApplication` as a Java Application.

**2. Frontend** (second terminal)

    cd frontend
    npm install
    npm run dev

Open http://localhost:5173

| Role | Email | Password |
|---|---|---|
| Admin | admin@queueless.com | admin123 |
| Staff | staff@queueless.com | staff123 |
| Customer | register on the login page | |

Use a separate browser profile or incognito window for each role (one login is stored per browser).

## How the queue works
- Each service has its own queue; tokens start at 1 every day.
- A customer can hold one open token per service per day, up to 30 days ahead.
- WAITING → CALLED → COMPLETED or NO_SHOW. Only WAITING tokens can be cancelled.
- One token per service is served at a time.

## API
| Method | URL | Who |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | anyone |
| GET | /api/services | logged in |
| POST, PUT, DELETE | /api/services, /api/services/{id} | admin |
| POST | /api/appointments | customer |
| GET / PUT | /api/appointments/my, /api/appointments/{id}/cancel | customer |
| GET / POST | /api/queue/{serviceId}, /api/queue/{serviceId}/next | staff, admin |
| PUT | /api/queue/appointments/{id}/status | staff, admin |
| GET | /api/admin/customers, /api/admin/appointments, /api/admin/staff | admin |
| POST / PUT | /api/admin/staff, /api/admin/staff/{id}/active | admin |

## Testing
- `cd backend && mvn test` (JUnit 5, uses in-memory H2)
- Postman: import `postman/ (in the backend zip) QueueLess.postman_collection.json` and run requests top to bottom.

## Free deployment (check each provider's current free limits)
1. Database: a free MySQL, e.g. Aiven.
2. Backend: e.g. Render, "Web Service" with Docker, root directory `backend`. Set
   `DB_URL` (jdbc:mysql://host:port/dbname?sslMode=REQUIRED), `DB_USER`, `DB_PASSWORD`,
   `JWT_SECRET` (32+ random characters), `ADMIN_PASSWORD`, `STAFF_PASSWORD`, `CORS_ORIGINS` (your frontend URL, no trailing slash).
3. Frontend: e.g. Netlify or Vercel, root `frontend`, build `npm run build`, output `dist`,
   variable `VITE_API_URL` = your backend URL (no trailing slash).

Set the passwords before the first start: they are only used when the accounts are created.
