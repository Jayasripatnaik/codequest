# CodeQuest — V1

A minimal but complete vertical slice of CodeQuest:

Register → Login → View Challenge → Submit Java Code → Get Pass/Fail Results → Earn XP

## What's included

**Backend** (`backend/`) — Java 17, Spring Boot 3, Spring Security + JWT, H2 file database (no separate DB install needed), a code-execution service that compiles and runs submitted Java against test cases.

**Frontend** (`frontend/`) — React + TypeScript + Vite, plain textarea code editor, login/register/challenge pages, axios API client.

Two challenges are seeded automatically the first time you start the backend: "Find the Largest Number" and "Sum of Array".

## Prerequisites

Install these first if you don't have them:

1. **Java 17 or later (JDK, not just JRE)** — https://adoptium.net/ — after installing, verify with `java -version` and `javac -version` in a terminal. **`javac` must be available**, since the app compiles submitted code at runtime.
2. **Maven** — https://maven.apache.org/download.cgi (or use the wrapper if you generate one via `mvn -N wrapper:wrapper` after your first successful build)
3. **Node.js 18+** — https://nodejs.org — verify with `node -v`

## Running the backend

```bash
cd backend
mvn spring-boot:run
```

First run will download dependencies — this can take a few minutes. Once it's up, it listens on `http://localhost:8080`.

You can browse the database at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/codequest`, user `sa`, blank password).

## Running the frontend

In a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Register an account, pick a challenge, write your solution in the textarea, and click "Run & Submit".

## How the code execution works (and its limits)

When you submit code, the backend:
1. Wraps your method inside a generated `Solution.java`
2. Generates a `Main.java` that calls your method once per test case and prints the result
3. Runs `javac` then `java` in a temporary directory, with a 10 second timeout
4. Compares actual vs expected output per test case

**This is safe for local, single-user learning use only.** It is not safe to deploy publicly as-is, because it runs arbitrary submitted code directly on the host machine with the same permissions as the server. Before any public deployment, replace `CodeExecutionService` with execution inside a sandboxed, resource-capped container (e.g., a short-lived Docker container per submission, no network access, dropped privileges) — this is called out directly in the project design doc under "Coding Battle" and the execution pipeline diagram.

## What V1 deliberately leaves out (next steps)

Per the phased plan in the design doc:

- **V2 — Gamification:** levels, badges, daily challenges, streaks, leaderboards (Redis sorted sets)
- **V3 — Social:** profiles, following, challenge friends, comments
- **V4 — Advanced:** live 1v1 battles over WebSocket, tournaments, plagiarism detection

Also worth doing soon, even within V1 scope:
- Support method signatures beyond a single `int[]` parameter (strings, multiple params, `List<Integer>`, etc.) by extending `CodeExecutionService.buildMainSource`
- Swap the plain `<textarea>` for the Monaco Editor (`@monaco-editor/react`) for syntax highlighting
- Add more seeded challenges by extending `DataSeeder`
- Move the JWT secret out of `application.properties` into an environment variable before deploying anywhere

## Project structure

```
backend/
  src/main/java/com/codequest/
    entity/        User, Challenge, TestCase, Submission
    repository/     Spring Data JPA repositories
    security/       JwtUtil, JwtAuthFilter
    config/         SecurityConfig, DataSeeder
    service/        AuthService, CodeExecutionService, SubmissionService
    controller/     AuthController, ChallengeController, SubmissionController
    dto/            Request/response payloads

frontend/
  src/
    api/client.ts          axios instance with JWT header
    context/AuthContext.tsx
    pages/Login.tsx, Register.tsx, ChallengeList.tsx, ChallengeDetail.tsx
    App.tsx, main.tsx
```
