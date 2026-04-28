# Smart Task Manager API

A clean Spring Boot backend for managing tasks, with an AI-powered feature that automatically summarises lengthy task descriptions into a short, actionable one-liner using the Google Gemini API.

---

## Tech Stack

| Layer | Choice | Reason |
|-------|--------|--------|
| Framework | Spring Boot 3.2 | Familiar from coursework; fast to scaffold |
| Persistence | H2 in-memory + Spring Data JPA | No external DB setup needed; fits the spec |
| AI | Google Gemini API (REST) | No SDK needed; straightforward HTTP call |
| Language | Java 17 | Required by Spring Boot 3.x |
| Build | Maven | Standard Java build tool |

---

## Prerequisites

- Java 17+
- Maven 3.6+
- A Google Gemini API key ([get one here](https://aistudio.google.com/app/apikey))

---

## Setup & Run

### 1. Clone the repository

```bash
git clone <your-repo-url>
cd smart-task-manager
```

### 2. Set your Gemini API key

```bash
export GEMINI_API_KEY=your-api-key-here
```

### 3. Build and run

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

---

## API Endpoints

### POST /tasks — Create a task

```bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Fix login bug",
    "description": "Users are reporting that after three failed login attempts, the account gets locked but the lockout timer resets incorrectly when the server restarts. This is causing accounts to remain locked indefinitely, requiring manual admin intervention. The issue appears to be in the session management layer — specifically in how the lockout timestamp is persisted."
  }'
```

**Response (201 Created):**
```json
{
  "id": 1,
  "title": "Fix login bug",
  "description": "Users are reporting that...",
  "status": "PENDING",
  "aiSummary": "Fix persistent account lockout caused by lockout timer resetting on server restart",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

> **Note:** `aiSummary` is only populated when the description exceeds 100 characters. Short descriptions are already concise and don't need summarising.

---

### PATCH /tasks/{id} — Mark a task as complete

```bash
curl -X PATCH http://localhost:8080/tasks/1
```

**Response (200 OK):**
```json
{
  "id": 1,
  "title": "Fix login bug",
  "status": "COMPLETED",
  ...
}
```

---

### GET /tasks — List all tasks

```bash
curl http://localhost:8080/tasks
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Fix login bug",
    "status": "COMPLETED",
    "aiSummary": "Fix persistent account lockout caused by lockout timer resetting on server restart",
    ...
  }
]
```

---

## AI Smart Feature: Auto Task Summary

When you create a task with a description longer than 100 characters, the API automatically calls the Gemini API to generate a concise, actionable one-liner and stores it in the `aiSummary` field.

- If the description is short, no API call is made (saves latency and tokens).
- If the AI call fails for any reason, the task is **still created** — the summary is simply null. AI failure never blocks task creation.

### How the Gemini API call works (simplified)

The app sends a POST request to:

```
https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=YOUR_API_KEY
```

With a body like:

```json
{
  "contents": [
    {
      "parts": [
        {
          "text": "Summarise this task description in one short, actionable sentence: <description here>"
        }
      ]
    }
  ]
}
```

The response JSON looks like this:

```json
{
  "candidates": [
    {
      "content": {
        "parts": [
          {
            "text": "Fix persistent account lockout caused by lockout timer resetting on server restart"
          }
        ]
      }
    }
  ]
}
```

The app extracts `candidates[0].content.parts[0].text` and saves it as the `aiSummary`.

---

## H2 Console (optional debugging)

While the app is running, visit `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:taskdb`
- Username: `sa`
- Password: *(leave blank)*
