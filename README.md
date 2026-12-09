
# SmartHospital

SmartHospital is a web application prototype for hospital appointments and doctor queues. It includes a static HTML/CSS/JavaScript frontend and a Spring Boot REST API backed by MySQL.

## Features

- Browse hospitals and doctors
- Register and log in as a patient
- Book, view, and cancel appointments
- View doctor schedules and queue status
- Check the backend health endpoint

## Technology

- Java 17 and Spring Boot 3.3
- Spring Web, Spring Data JPA, and Bean Validation
- MySQL
- HTML, CSS, and vanilla JavaScript

## Project layout

```text
backend/   Spring Boot API and tests
frontend/  Static web pages, styles, and JavaScript
```

## Requirements

- JDK 17
- MySQL running on `localhost:3306`
- Python 3 or the VS Code Live Server extension to serve the frontend

The backend uses the MySQL database `smart_hospital` and username `root` by default. It reads the database password from the `DB_PASSWORD` environment variable. The database is configured for creation on startup, so the MySQL user must have permission to create it.


### Serve the frontend

Open a second terminal from the project root:

```powershell
cd frontend
python -m http.server 5500
```

Then open `http://localhost:5500` in your browser. Alternatively, serve the `frontend` folder with VS Code Live Server. The frontend's API base URL is configured in `frontend/js/api.js`.

If the browser reports a CORS error, configure the backend to allow the origin used by your frontend server. CORS settings currently vary between API controllers.

## API overview

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/health` | Backend health check |
| `POST` | `/api/auth/login` | Patient login |
| `POST` | `/api/patients` | Patient registration |
| `GET` | `/api/hospitals` | List hospitals |
| `GET` | `/api/hospitals/{id}/doctors` | List doctors at a hospital |
| `GET` | `/api/doctors` | List doctors |
| `POST` | `/api/appointments` | Book an appointment |
| `GET` | `/api/appointments/patient/{patientId}` | List a patient's appointments |
| `PUT` | `/api/appointments/{appointmentId}/cancel` | Cancel an appointment |
| `GET` | `/api/queue/doctor/{doctorId}/date/{date}` | View a doctor's queue for a date |
| `GET` | `/api/queue/doctor/{doctorId}/current` | View the current queue token |

## Notes

- The backend creates or updates the database schema, but the project does not include a database seed script.
- This is a prototype. Do not use it with real patient information or deploy it publicly without adding appropriate authentication, authorization, and security protections.
