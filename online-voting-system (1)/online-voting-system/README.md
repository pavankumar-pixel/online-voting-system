# Online Voting System
**Stack: Spring Boot · MySQL · HTML · CSS · JavaScript**

---

## Prerequisites
| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |

---

## 1 · Database Setup

Start MySQL and run the schema script:

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

Or just let Spring Boot create the tables automatically (see step 2).

---

## 2 · Configure Database Credentials

Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/voting_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root        # ← your MySQL username
spring.datasource.password=root        # ← your MySQL password
```

Spring Boot will **auto-create all tables** on first run (`ddl-auto=update`).

---

## 3 · Build & Run

```bash
cd backend
mvn spring-boot:run
```

Or build a JAR:

```bash
mvn clean package
java -jar target/online-voting-system-1.0.0.jar
```

The server starts at **http://localhost:8080**

---

## 4 · Default Admin Credentials

On first startup the app seeds a default admin:

| Field    | Value      |
|----------|------------|
| Username | `admin`    |
| Password | `admin123` |

Change these after first login.

---

## 5 · Application Pages

| URL | Description |
|-----|-------------|
| `http://localhost:8080/` | Home page |
| `http://localhost:8080/pages/admin-login.html` | Admin login |
| `http://localhost:8080/pages/admin-dashboard.html` | Admin dashboard |
| `http://localhost:8080/pages/admin-candidates.html` | Manage candidates |
| `http://localhost:8080/pages/admin-voters.html` | Manage voters |
| `http://localhost:8080/pages/voter-login.html` | Voter login |
| `http://localhost:8080/pages/voter-dashboard.html` | Voter dashboard |
| `http://localhost:8080/pages/voter-vote.html` | Cast vote |
| `http://localhost:8080/pages/results.html` | Live results |

---

## 6 · REST API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/healthz` | Health check |
| POST | `/api/auth/admin/login` | Admin login |
| POST | `/api/auth/admin/logout` | Admin logout |
| POST | `/api/auth/voter/login` | Voter login |
| POST | `/api/auth/voter/logout` | Voter logout |
| GET | `/api/auth/session` | Get current session |
| GET | `/api/candidates` | List all candidates |
| POST | `/api/candidates` | Create candidate (admin) |
| PUT | `/api/candidates/{id}` | Update candidate (admin) |
| DELETE | `/api/candidates/{id}` | Delete candidate (admin) |
| GET | `/api/voters` | List all voters (admin) |
| POST | `/api/voters` | Register voter (admin) |
| POST | `/api/votes` | Cast a vote (voter) |
| GET | `/api/election/status` | Get election status |
| POST | `/api/election/start` | Start election (admin) |
| POST | `/api/election/end` | End election (admin) |
| GET | `/api/results` | Get results with counts |

---

## 7 · Project Structure

```
online-voting-system/
└── backend/
    ├── pom.xml
    └── src/
        └── main/
            ├── java/com/voting/
            │   ├── VotingApplication.java
            │   ├── config/
            │   │   ├── DataInitializer.java   ← seeds admin
            │   │   └── WebConfig.java         ← CORS + static
            │   ├── controller/
            │   │   ├── AuthController.java
            │   │   ├── CandidateController.java
            │   │   ├── ElectionController.java
            │   │   ├── HealthController.java
            │   │   ├── ResultsController.java
            │   │   └── VoteController.java / VoterController.java
            │   ├── model/
            │   │   ├── Admin.java  Voter.java  Candidate.java
            │   │   ├── Vote.java   Election.java
            │   ├── repository/    (JPA interfaces)
            │   └── service/
            │       ├── AuthService.java
            │       ├── CandidateService.java
            │       ├── ElectionService.java
            │       ├── ResultsService.java
            │       └── VoterService.java
            └── resources/
                ├── application.properties
                ├── schema.sql
                └── static/
                    ├── index.html
                    ├── css/style.css
                    ├── js/
                    │   ├── app.js      ← API helper, toast, auth
                    │   └── navbar.js   ← shared navbar
                    ├── images/
                    └── pages/
                        ├── admin-login.html
                        ├── admin-dashboard.html
                        ├── admin-candidates.html
                        ├── admin-voters.html
                        ├── voter-login.html
                        ├── voter-dashboard.html
                        ├── voter-vote.html
                        └── results.html
```

---

## 8 · Typical Workflow

1. **Admin** logs in → adds candidates → registers voters
2. **Admin** starts the election from dashboard
3. **Voters** log in with their Voter ID + password → cast vote
4. Anyone can view **live results** at `/pages/results.html`
5. **Admin** ends the election → winner is declared

---

## Password Hashing

Passwords are hashed using `SHA-256(password + "voting_salt_2024")` — same algorithm as the original project. No external library needed.
