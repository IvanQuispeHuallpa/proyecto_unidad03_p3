# EPIS — Agent Guide

Spring Boot 3.3.5 / Java 17 / MySQL / Thymeleaf / Maven + Python 3 / Tkinter.

---

## Build & test

```powershell
./mvnw.cmd compile -q              # quick compile check (any project)
./mvnw.cmd clean package -DskipTests   # production JAR
```

No unit tests. All projects use `@SpringBootTest` integration tests (skip by default).

---

## Architecture — projects

| Project | Port | BD | HTTPS | Role |
|---------|------|-----|-------|------|
| **EPIS** (monolith) | 8087 | `epis` | No | SISTA, Tutoria, RSU, Dashboard |
| **objetos-microservice** | 8088 | — | No | Objetos Perdidos UI (consume API) |
| **api-rest** | 8089 | `epis` | Si | EPIS Data API (objetos, entregas, catalogos) |
| **api-usuarios** | 8091 | `epis` | Si | Users API (CRUD + auth) |
| **admin-desktop** | — | — | — | Python/Tkinter admin app (consume Users API) |

```
EPIS_FINAL/
├── src/                          # EPIS Monolith (port 8087)
├── api-rest/                     # EPIS Data API (port 8089, HTTPS)
├── api-usuarios/                 # Users API (port 8091, HTTPS)
├── objetos-microservice/         # Objetos UI (port 8088, sin BD)
├── admin-desktop/                # Python/Tkinter desktop app
├── database/
│   ├── mysql/epis.sql            # BD unica MySQL (idempotente)
│   └── sqlserver/epis.sql        # BD unica SQL Server (idempotente)
└── docs/
    ├── API.md                    # EPIS Data API endpoints
    └── ARQUITECTURA.md           # Arquitectura completa
```

---

## Database

- **MySQL only** (driver `mysql-connector-j`). Single script: `database/mysql/epis.sql`.
- **SQL Server** at `database/sqlserver/epis.sql`.
- `spring.jpa.hibernate.ddl-auto=none` en todos los proyectos JPA.
- Credenciales via env vars: `DATABASE_URL` / `DB_USER` / `DB_PASSWORD`.

---

## Run order (indiferente, solo BD primero)

1. MySQL → ejecutar `database/mysql/epis.sql`
2. `api-usuarios` → `mvnw.cmd spring-boot:run` (8091)
3. `api-rest` → `mvnw.cmd spring-boot:run` (8089)
4. `objetos-microservice` → `mvnw.cmd spring-boot:run` (8088)
5. EPIS Monolith → `mvnw.cmd spring-boot:run` (8087)
6. Desktop app: `cd admin-desktop && python main.py`

---

## Key conventions

- APIs internas se comunican via HTTPS (cert autofirmado en dev).
- Microservicio consume api-rest via RestTemplate (no tiene BD).
- Desktop app consume api-usuarios via requests.
- Monolith usa JPA + JdbcTemplate (modulos mixtos).
- Templates Thymeleaf en `src/main/resources/templates/`.
- Login: Form + OAuth2 (Google + Azure AD) en el monolith; form login en APIs.
- Scheduling: `AlertaInasistenciaScheduler` via `@EnableScheduling`.
- Deploy: single JAR → Azure Web App (Linux, Java 17).
