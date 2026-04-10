# Real-Time Disaster Prediction and Response System

Single Maven project: **JavaFX desktop UI** + **Spring Boot** backend + **HttpServlets** + **MySQL (JDBC)** + **Weka ML** (CSV dataset).

## Tech stack

| Layer | Technology |
|--------|------------|
| Frontend | JavaFX (Login → Register → Dashboard with sidebar) |
| Backend | Spring Boot 3 (embedded Tomcat) |
| API | `AuthServlet`, `DisasterServlet` (JSON over HTTP) |
| Database | MySQL + Spring JDBC (`UserRepository`, `DisasterRepository`, `SolutionRepository`) |
| ML | Weka (Naive Bayes on `data/disaster_training.csv`), 80/20 split + 10-fold CV, metrics in console |

## Prerequisites

- JDK 17+
- Maven 3.8+
- MySQL 8+

## Database setup

1. Create database:

```sql
CREATE DATABASE disaster_response_db;
```

2. Update `src/main/resources/application.properties` with your MySQL user/password.

3. On first run, Spring runs `schema.sql` (`spring.sql.init.mode=always`) to create `users`, `disasters`, `solutions`.

## Run (NetBeans or CLI)

1. **Build**

```bash
cd RealTimeDisasterSystem
mvn clean package -DskipTests
```

2. **Run JavaFX + Spring Boot**

```bash
mvn javafx:run
```

Or run `com.disaster.javafx.MainApp` from NetBeans (Maven project).

3. **Flow**

- App starts **Login** first (mandatory).
- Register stores **BCrypt**-hashed passwords in MySQL.
- After login, **Dashboard** loads; all disaster actions call `http://localhost:8080/api/...` servlets.

## Key packages

- `com.disaster.javafx` — `MainApp`, `LoginUI`, `RegisterUI`, `DashboardUI`
- `com.disaster.controller` — `AuthController`, `DisasterController`
- `com.disaster.service` — `AuthService`, `DisasterService`
- `com.disaster.repository` — JDBC repositories
- `com.disaster.servlet` — `AuthServlet`, `DisasterServlet`
- `com.disaster.ml` — `DisasterModel` (Weka)

## API endpoints (servlets)

| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/auth/login` | JSON: `username`, `password` |
| POST | `/api/auth/register` | JSON: `username`, `password`, `confirmPassword` |
| POST | `/api/disaster/predict` | Weather / sensor fields |
| GET | `/api/disaster/history` | Prediction history |
| GET | `/api/disaster/alerts` | High/Critical alerts |
| GET | `/api/disaster/solutions` | Safety text by disaster type |

## ML notes

- Training CSV: `src/main/resources/data/disaster_training.csv`
- Classifier: **Naive Bayes** (comment in `DisasterModel` explains switching to **J48**)
- Console output: 10-fold CV accuracy + 80–20 holdout accuracy

## Troubleshooting

- **Connection refused** from UI: wait until Tomcat has started (Spring Boot runs in `MainApp.init()`).
- **MySQL errors**: verify DB exists, credentials, and that `schema.sql` ran successfully.
