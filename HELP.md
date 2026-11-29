# Cyber Range — Developer Help

Technical reference, development commands and troubleshooting guide for the Cyber Range and Automated Defensive Skills Assessment System.

For product architecture and installation instructions, see [README.md](README.md).

For development and coding-agent rules, see [CLAUDE.md](CLAUDE.md).

---

## 1. Environment Verification

Run the following commands in PowerShell:

```powershell
java -version
git --version
node --version
npm --version
python --version
docker --version
docker compose version
```

The project requires Java 21.

Check the Maven Wrapper:

```powershell
.\mvnw.cmd --version
```

Check Docker availability:

```powershell
docker info
docker context ls
```

Docker Desktop must be running in Linux container mode.

---

## 2. Backend Commands

Run these commands from the repository root.

### Compile

```powershell
.\mvnw.cmd clean compile
```

### Run Tests

```powershell
.\mvnw.cmd test
```

### Build

```powershell
.\mvnw.cmd clean package
```

### Start the Application

```powershell
.\mvnw.cmd spring-boot:run
```

The managed Windows runtime coordinates the Backend, Frontend and Runner processes.

### Backend-only Mode

```powershell
$env:CYBER_RANGE_MANAGED = "false"

.\mvnw.cmd spring-boot:run
```

Restore the default managed runtime configuration:

```powershell
Remove-Item Env:CYBER_RANGE_MANAGED -ErrorAction SilentlyContinue
```

### Run Specific Integration Tests

```powershell
.\mvnw.cmd test "-Dtest=SshPracticeIntegrationTest"
```

```powershell
.\mvnw.cmd test "-Dtest=SshWorkflowIntegrationTest"
```

```powershell
.\mvnw.cmd test "-Dtest=WebPracticeIntegrationTest"
```

Database-backed integration tests require their appropriate isolated test database configuration.

Never run destructive integration tests against the main application database.

---

## 3. Frontend Commands

Navigate to the Frontend directory:

```powershell
cd frontend
```

### Install Dependencies

```powershell
npm.cmd ci
```

### TypeScript Validation

```powershell
npx tsc --noEmit
```

### Production Build

```powershell
npm.cmd run build
```

### ESLint

```powershell
npm.cmd run lint
```

### Development Server

```powershell
npm.cmd run dev
```

Start the Frontend manually only when the managed runtime is disabled or not running.

### Return to Repository Root

```powershell
cd ..
```

---

## 4. PostgreSQL Troubleshooting

### Check PostgreSQL Service

```powershell
Get-Service *postgres*
```

### Check Database Connectivity

```powershell
Test-NetConnection localhost -Port 5432
```

### Connect to the Database

If PostgreSQL is available on PATH:

```powershell
psql -U postgres -d cyber_range_db
```

For a custom PostgreSQL installation, use the full path to `psql.exe`.

### PostgreSQL Inspection Commands

```sql
SELECT current_database();

SELECT current_schema();

SELECT version();
```

List tables:

```text
\dt
```

Inspect a table:

```text
\d table_name
```

Exit PostgreSQL:

```text
\q
```

### Database Backup

```powershell
pg_dump -U postgres -Fc -f cyber_range_db.backup cyber_range_db
```

Verify that the backup archive is readable:

```powershell
pg_restore --list cyber_range_db.backup
```

Store backups securely outside the repository.

Always verify backups before applying database migrations.

Do not recreate, truncate or reset the main database to resolve routine application errors.

---

## 5. Docker and Laboratory Diagnostics

### List Running Containers

```powershell
docker ps
```

### List All Containers

```powershell
docker ps -a
```

### List Docker Compose Projects

```powershell
docker compose ls
```

### List Docker Networks

```powershell
docker network ls
```

### List Docker Volumes

```powershell
docker volume ls
```

### Inspect Container Status

```powershell
docker inspect <container-name>
```

### View Container Logs

```powershell
docker logs --tail 100 <container-name>
```

### Monitor Resource Usage

```powershell
docker stats --no-stream
```

### Validate SSH Lab Configuration

From the repository root:

```powershell
docker compose -f .\cyber-range-lab\compose.yaml config --quiet
```

### Validate Web Lab Configuration

```powershell
docker compose -f .\cyber-range-lab\web\compose.yaml config --quiet
```

The application and Runner manage laboratory lifecycle operations.

Use the Lab Workflow interface for normal laboratory startup and shutdown.

Do not manually start duplicate laboratory instances while the managed Runner is active.

Do not delete laboratory volumes or historical evidence during routine troubleshooting.

---

## 6. Runtime Diagnostics

### Local Service Addresses

| Component | Address |
|---|---|
| Frontend | http://127.0.0.1:5173 |
| Backend | http://127.0.0.1:8080 |
| REST API | http://127.0.0.1:8080/api/v1 |
| PostgreSQL | 127.0.0.1:5432 |

### Check Listening Ports

```powershell
Get-NetTCPConnection -State Listen -LocalPort 8080,5173,5432
```

### Check Backend Connectivity

```powershell
Test-NetConnection localhost -Port 8080
```

### Check Frontend Connectivity

```powershell
Test-NetConnection localhost -Port 5173
```

### Inspect Runtime Logs

```powershell
Get-ChildItem .\target\runtime-logs -Recurse -File
```

Read the latest lines of a selected log:

```powershell
Get-Content <log-file-path> -Tail 100
```

Monitor a selected log:

```powershell
Get-Content <log-file-path> -Tail 50 -Wait
```

Runtime logs may contain internal application information.

Do not publish logs containing credentials, tokens or sensitive data.

---

## 7. Common Problems

| Problem | Possible Cause | Recommended Action |
|---|---|---|
| Backend cannot start | PostgreSQL unavailable | Check database service and port 5432 |
| Database authentication failed | Incorrect credentials | Check local configuration |
| JWT configuration error | Missing or invalid signing key | Check JWT_SECRET configuration |
| Port 8080 already in use | Another Backend process | Identify the process before stopping it |
| Port 5173 already in use | Duplicate Vite process | Check managed and manual Frontend processes |
| Frontend dependency error | Missing dependencies | Run npm ci |
| TypeScript compilation error | Type mismatch or invalid component | Run npx tsc --noEmit |
| Docker preflight failed | Docker Desktop unavailable | Check Docker status and context |
| Runner authentication failed | Runtime configuration or duplicate Runner | Inspect logs and restart the managed application |
| Lab not ready | Missing heartbeat or unhealthy service | Check Lab Workflow and Runner logs |
| Missing table or column | Database schema mismatch | Inspect migration history |
| HTTP 400 | Invalid request | Check request DTO and validation |
| HTTP 401 | Missing or invalid authentication | Check login session |
| HTTP 403 | Insufficient permission | Check system role and exercise assignment |
| HTTP 404 | Resource not found | Check resource identifier and API contract |
| HTTP 409 | Invalid state transition or conflict | Check current exercise, lab or assessment state |
| HTTP 500 | Unexpected server error | Inspect Backend logs |

Do not bypass authorization, validation or laboratory isolation to resolve application errors.

---

## 8. Git Reference

### Check Working Tree

```powershell
git status
```

### Check Current Branch

```powershell
git branch --show-current
```

### View Recent Commits

```powershell
git log -5 --oneline
```

### Review Changes

```powershell
git --no-pager diff
```

### Review Change Statistics

```powershell
git --no-pager diff --stat
```

### Check Whitespace Errors

```powershell
git diff --check
```

### Review Latest Commit

```powershell
git --no-pager show --stat HEAD
```

### Review Lines Changed Per File

```powershell
git --no-pager show --numstat --format= HEAD
```

Never commit secrets, database backups, runtime logs or generated build artifacts.

---

## 9. Official Reference Documentation

### Java and Maven

- [Java 21 Documentation](https://docs.oracle.com/en/java/javase/21/)
- [Apache Maven Documentation](https://maven.apache.org/guides/index.html)
- [Maven Wrapper](https://maven.apache.org/wrapper/)

### Spring Boot and Backend

- [Spring Boot Reference](https://docs.spring.io/spring-boot/)
- [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/4.1.1/maven-plugin)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Framework](https://docs.spring.io/spring-framework/reference/)
- [Spring Guides](https://spring.io/guides)

### Frontend

- [React](https://react.dev/)
- [TypeScript](https://www.typescriptlang.org/docs/)
- [Vite](https://vite.dev/guide/)
- [Tailwind CSS](https://tailwindcss.com/docs)
- [React Router](https://reactrouter.com/)
- [Axios](https://axios-http.com/docs/intro)
- [Lucide](https://lucide.dev/)
- [ESLint](https://eslint.org/docs/latest/)
- [npm](https://docs.npmjs.com/)

### Database

- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

### Laboratory Runtime

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose](https://docs.docker.com/compose/)
- [Python Documentation](https://docs.python.org/3/)

### Development Tools

- [Git Documentation](https://git-scm.com/doc)
- [PowerShell Documentation](https://learn.microsoft.com/powershell/)
- [IntelliJ IDEA Documentation](https://www.jetbrains.com/help/idea/)

---

## 10. Project-Specific Documentation

| Document | Purpose |
|---|---|
| [README.md](README.md) | Product overview and startup instructions |
| [CLAUDE.md](CLAUDE.md) | Development and coding-agent rules |
| [Architecture](docs/02-architecture.md) | System architecture |
| [Database](docs/03-database.md) | Database design |
| [Security](docs/04-security.md) | Security requirements |
| [API](docs/05-api.md) | REST API contracts |
| [Assessment and Scoring](docs/06-assessment-and-scoring.md) | Assessment and scoring rules |
| [Coding Convention](docs/07-project-structure-coding-convention.md) | Development conventions |
| [SSH Scenario](docs/scenarios/ssh-brute-force.md) | SSH training specification |
| [Web Scenario](docs/scenarios/web-attack.md) | Web training specification |
| [Implementation Progress](docs/IMPLEMENTATION_PROGRESS.md) | Development status |

Use current source code, configuration and verified runtime behavior when troubleshooting implementation issues.

---

This document is intended as a practical technical reference for developers maintaining the Cyber Range platform.