# TaskHub

A tiny task tracker built as two independent microservices plus a React frontend:

- **user-service** — Java + Spring Boot, owns user data (H2, port 8081)
- **task-service** — Kotlin + Spring Boot, owns task data (H2, port 8082), calls user-service over REST
- **frontend** — React + Vite, talks to both services directly from the browser (port 5173)

## Running locally

You need Java 17+, Maven, Node 18+, and npm installed.

### 1. User Service (start first)
```
cd user-service
mvn spring-boot:run
```
Or in IntelliJ: `File > Open` → select the `user-service` folder → run `UserServiceApplication`.

### 2. Task Service (start second — it calls User Service on task creation)
```
cd task-service
mvn spring-boot:run
```
Or in IntelliJ: open `task-service` as its own project (it's a separate Maven module from user-service) → run `TaskServiceApplication`.

### 3. Frontend
```
cd frontend
npm install
npm run dev
```
Open the URL Vite prints (usually http://localhost:5173).

### Verify with curl before touching the frontend
```
curl -X POST http://localhost:8081/users -H "Content-Type: application/json" -d "{\"name\":\"Arun\",\"email\":\"arun@example.com\"}"
curl http://localhost:8081/users
curl -X POST http://localhost:8082/tasks -H "Content-Type: application/json" -d "{\"title\":\"Set up repo\",\"description\":\"Init project\",\"assignedUserId\":1}"
curl http://localhost:8082/tasks
```

### Docker (backend services only, stretch goal)
```
cd user-service && docker build -t user-service . && docker run -p 8081:8081 user-service
cd task-service && docker build -t task-service . && docker run -p 8082:8082 task-service
```

## Design decision: how the frontend resolves assignee names

Task Service's `Task` entity only stores `assignedUserId` — it never calls
User Service on every `GET /tasks`, because that would make listing tasks
slow and fragile (one extra network hop per task, on every page load, with
every hop being a new way for the page to break). Instead, the **frontend**
fetches the full user list once per Tasks-page load and builds an
`id -> user` lookup map in memory, then resolves each row's assignee name
from that map. The one place Task Service *does* call User Service is
`POST /tasks`, where it needs a definite yes/no on "does this user exist"
before it will let the task be created — that's the actual microservices
boundary this assignment is testing, and it's also why the two failure
modes (user doesn't exist vs. User Service is down) are handled as different
exceptions with different HTTP statuses (400 vs 503).

## API summary

**User Service** (`localhost:8081`)
- `POST /users` — `{ name, email }`
- `GET /users`
- `GET /users/{id}`
- `DELETE /users/{id}`

**Task Service** (`localhost:8082`)
- `POST /tasks` — `{ title, description, assignedUserId }`
- `GET /tasks` or `GET /tasks?assignedUserId=1`
- `PUT /tasks/{id}/status` — `{ status: "IN_PROGRESS" }`
- `DELETE /tasks/{id}`

## Known limitations (intentionally out of scope)
- No authentication.
- Deleting a user doesn't cascade to their tasks — those tasks just show
  "User #N" instead of a name, since Task Service has no way to know a user
  was removed.
- H2 is in-memory, so all data resets on every restart.
