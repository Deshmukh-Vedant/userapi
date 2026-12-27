# User API

Spring Boot REST API with user registration and login. Passwords are stored as BCrypt hashes in an H2 database using Spring Data JPA.

## Run

```powershell
.\mvnw spring-boot:run
```

## Endpoints

| Method | URL | Body | Result |
|---|---|---|---|
| POST | `/auth/register` | `{"username":"...","password":"..."}` | 201 Registered |
| POST | `/auth/login` | `{"username":"...","password":"..."}` | Placeholder token, or 401 |

Passwords must be 8 to 72 bytes. The token is a placeholder, not a real JWT.