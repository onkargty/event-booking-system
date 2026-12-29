# Event Booking & Management System

A complete full-stack internship project built with React and Spring Boot.

## Technology

- React 18 + Vite
- Java 21 + Spring Boot 3.3
- Spring Security + JWT
- Spring Data JPA + PostgreSQL (production), H2 (local development/tests)
- Swagger/OpenAPI
- Axios

## Run

Requirements: Java 21, Apache Maven, and Node.js (including npm). On Windows,
double-click `start.bat`; it uses the optional local Maven distribution if
present, otherwise it uses Maven on `PATH`.

### Backend

1. Run with the H2 development profile (the demo accounts are only seeded in H2/dev):
   ```bash
   cd backend
   mvn spring-boot:run -Dspring-boot.run.profiles=h2
   ```
   API: `http://localhost:8080`
   Swagger: `http://localhost:8080/swagger-ui/index.html`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Admin | admin@eventbooking.com | admin123 |
| User | user@eventbooking.com | user123 |
| Organizer | organizer@eventbooking.com | organizer123 |

These are local-development demo accounts. The login page provides separate attendee, organizer, and administrator sign-in options. Public registration creates attendee accounts only; organizer and administrator privileges are not selectable during registration.

## Core API routes

- `GET /` redirects to the frontend (`APP_FRONTEND_URL`, default `http://localhost:5173`)
- `POST /api/auth/register`
- `POST /api/contact` (stores a contact message; does not send email)
- `POST /api/auth/login`
- `GET /api/events`
- `GET /api/events/{id}`
- `GET /api/categories`
- `POST /api/bookings/events/{eventId}`
- `GET /api/bookings/my`
- `GET /api/bookings/{id}` (booking owner or admin)
- `PUT /api/bookings/{id}/cancel`
- `GET /api/admin/dashboard`
- `POST /api/admin/events`; `PUT/DELETE /api/admin/events/{id}`
- `POST /api/admin/categories`; `PUT/DELETE /api/admin/categories/{id}` (admin)
- `GET /api/admin/users` (admin)
- `GET /api/admin/bookings` (admin)
- `GET /api/admin/contact-messages` (admin)
- `GET/POST /api/organizer/events` (organizer; only their events)
- `PUT/DELETE /api/organizer/events/{id}` (organizer; only their events)

The admin dashboard includes per-event booking counts. The frontend also provides booking confirmation/details, user dashboard, category management, and registered-user views.
Online payment is not implemented. Event booking currently creates a demo booking without collecting payment; an optional payment integration may be added later.

## PostgreSQL production profile

The `prod` profile uses PostgreSQL, applies schema migrations from
`backend/src/main/resources/db/migration`, and validates the schema at startup.
Configure these environment variables in the hosting platform; do not commit them:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<database>?sslmode=require`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `APP_JWT_SECRET` (at least 32 random bytes)

Swagger is disabled by default in production; set `SWAGGER_ENABLED=true` only when needed.
The production profile does not seed demo users or events.

## H2 local development and tests

When no profile is explicitly configured, the backend defaults to the H2 local-development profile, which seeds the demo accounts. To run locally without PostgreSQL, build the backend and start the executable JAR:

```bash
cd backend
mvn package
java -jar target/event-booking-system-postgresql.jar --spring.profiles.active=h2
```

H2 uses an in-memory database; data is cleared when the backend restarts. Run backend API integration tests with `mvn test` from `backend`.
