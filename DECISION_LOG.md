# DECISION_LOG.md

> This file documents my thinking process, AI usage, trade-offs, and honest gaps in my submission.

---

## 1. Time Breakdown

| Phase | Time Spent | Notes |
|-------|-----------|-------|
| Reading the spec carefully | ~15 min | Underlined key requirements, noted what was optional |
| Project scaffolding (Spring Initializr + folder structure) | ~20 min | Used Spring Initializr mentally; set up pom.xml manually |
| Task entity, repository, service layer | ~30 min | Straightforward JPA setup |
| Controller + validation + exception handler | ~25 min | Wrote exception handler myself |
| AI summary service (Gemini API integration) | ~45 min | Most complex part; multiple iterations |
| Debugging + manual testing (curl) | ~30 min | Caught issues with response parsing |
| README + DECISION_LOG | ~25 min | Wrote from scratch, no AI |
| **Total** | **~3.5 hours** | Stopped at a clean, working state |

I deliberately stopped before reaching 6 hours once all required endpoints worked and the AI feature was solid.

---

## 2. Where AI Was Used — and Why

### Boilerplate scaffolding
- **What:** Initial `pom.xml` structure, JPA entity annotations, `@RestController` pattern.
- **Why:** These patterns are repetitive and well-defined. Spending 30 minutes hand-writing JPA boilerplate I've done 10 times before would waste time with zero learning or signal value.

### Gemini API request structure
- **What:** The JSON shape of the Gemini API request body (`contents`, `parts` array) and the endpoint URL format with the API key as a query parameter.
- **Why:** I didn't have the exact API spec memorised. AI gave me the skeleton; I verified it against the actual Google AI Studio docs and adjusted the prompt and error handling myself.

### Lombok annotations
- **What:** Suggested using `@Data` and `@NoArgsConstructor`.
- **Why:** Standard Java Lombok usage — the AI reminded me to add it to pom.xml. I already knew the annotations.

---

## 3. Where AI Was NOT Used — and Why

### DECISION_LOG.md (this file)
- **Why:** The assignment explicitly evaluates my thinking. Letting AI write this would completely defeat the purpose. Every word here reflects actual decisions I made.

### GlobalExceptionHandler
- **Why:** I wanted precise control over the JSON error format. I wrote it myself to practice writing `@RestControllerAdvice` handlers, which I've seen in tutorials but hadn't implemented from scratch before.

### AI summary service logic (threshold + fallback)
- **Why:** The decision to add a 100-character threshold before calling the AI, and the decision to swallow exceptions and return null rather than fail the whole request — these were judgement calls I made consciously. I didn't want AI to make this design decision for me.

### Prompt engineering for the summary
- **Why:** I wrote and iterated on the prompt myself. The quality of the AI summary depends entirely on the prompt, and this felt like the core "depth" the spec was asking about for the smart feature.

---

## 4. At Least 2 Bad AI Outputs (Required)

### Bad Output #1 — Overly complex exception handling

AI initially suggested wrapping every service method with a custom `TaskNotFoundException` class, a separate `ErrorResponse` DTO class, and mapping it in the handler. This added ~3 files for a feature a simple `.orElse(ResponseEntity.notFound().build())` inline handles in one line.

**How I caught it:** I re-read the spec: *"Do not over-engineer. A clean, minimal solution is strongly preferred."* The AI was pattern-matching to enterprise codebases. For a 6-hour intern assignment, that pattern is noise.

**What I changed:** Kept inline `Optional` handling in the controller. Only added a handler for validation errors and a catch-all. No custom exception classes.

---

### Bad Output #2 — Gemini API response parsing was fragile

When I asked AI to generate the Gemini API response parsing code, it gave me:

```java
String summary = response.getBody().get("candidates").toString();
```

This would throw a `ClassCastException` at runtime because `candidates` is a `List<Map<String, Object>>`, not a String. And even after fixing that, the actual text is nested two levels deep inside `content.parts[0].text`.

**How I caught it:** I traced through the actual Gemini API response JSON structure manually:

```json
{
  "candidates": [
    {
      "content": {
        "parts": [{ "text": "the summary text" }]
      }
    }
  ]
}
```

A `.toString()` call on a List gives you something like `[{content={parts=[{text=...}]}}]` — not the actual summary text.

**What I changed:** Properly cast each level to `List<Map<String, Object>>` and `Map<String, Object>`, drilled down to `candidates → content → parts → text`, and added null checks at each step so a malformed response doesn't crash the whole request.

---

### Bad Output #3  — Wrong Lombok import path suggested

AI suggested `import lombok.Getter; import lombok.Setter;` separately for every field. That's the old verbose Lombok style. I replaced all of that with `@Data` at the class level, which is cleaner and what the Lombok docs recommend for simple data classes.

---

## 5. Trade-offs Made

### ❌ No PATCH body — only marks complete
The spec says PATCH /tasks/{id} should "mark a task as complete." I interpreted this literally and didn't accept a request body. A production API would accept `{"status": "completed"}` in the body to be more flexible.
- **Justified?** Yes. The spec literally says "mark as complete" — a body-less PATCH is simpler and meets the requirement.

### ❌ No DELETE endpoint
Not required by the spec. Skipped entirely.
- **Justified?** Yes. Adding unrequested features burns time without adding evaluation value.

### ❌ No pagination on GET /tasks
For an in-memory H2 store with test data, this is fine. A production system would need Spring Pageable.
- **Justified?** Yes, within the scope of this assignment.

### ❌ No authentication / API keys
The spec doesn't mention auth. Adding Spring Security would triple the complexity for zero spec value.

### ✅ Description length threshold for AI calls
I decided NOT to call the Gemini API for descriptions under 100 characters. This avoids unnecessary API latency and cost for tasks where the description is already short and actionable.

---

## 6. What I Would Improve With More Time

### Priority 1 — Integration test for the AI summary path
Right now there's no test that mocks the Gemini API and verifies the summary is stored. I'd write a `@SpringBootTest` with a `MockServer` or `WireMock` to test the happy path and the failure fallback.

### Priority 2 — Move threshold to config
The 100-character threshold is hardcoded. I'd move it to `application.properties` (`ai.summary.min-description-length=100`) so it's easy to tune without redeployment.

### Priority 3 — Async AI summary generation
Currently the POST /tasks endpoint blocks while the Gemini API responds (~1-2 seconds). In a real service, I'd use `@Async` to generate the summary in the background and update the task once it's ready. For this assignment, synchronous is acceptable.

### Priority 4 — GET /tasks/{id}
I skipped a single-task fetch endpoint since it wasn't in the minimum spec. It's a 10-line addition I'd add next.

### Priority 5 — Switch to Gemini SDK if it matures
Right now I'm calling the Gemini REST API directly using `RestTemplate`. Google has a Java SDK (`google-ai-generativelanguage`) but it's still early and the REST approach is simpler and easier to debug for a project of this size. I'd revisit using the SDK once it's more stable.