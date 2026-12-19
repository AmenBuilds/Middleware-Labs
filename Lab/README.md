# Lab 2 notes and checkpoints

Use this file to collect the lab's note-taking prompts, questions, and expected checkpoint results as we work through each section.

## Part A — Domain and CDI wiring

### Solo checkpoint A

Complete this from memory with AI closed, then compare your diagram with the lab:

- Draw the CDI wiring from `BookService` to `BookRepository`, including the classes, annotations, and who injects whom.
- In two sentences, explain why `BookService` has a protected no-argument constructor.
- Compare your diagram with the one at the top of the lab. If they differ, reread Chapter 2, parts 3.1–3.2 and redraw it.

### Break-and-observe exercises

For each exercise, make the change, redeploy, record the observed error or behavior, then undo the change:

1. Add a second class implementing `BookRepository` with no qualifier. Note the ambiguous dependency error at deployment and whether it appears only after an injection point scans the dependency.
2. Remove the scope annotation from `InMemoryBookRepository`. Test whether its data survives between requests using two POSTs and a GET; note what `@Dependent` means.
3. Change the `@Inject` constructor in `BookService` to `private`. Record the runtime proxy creation error and compare its wording with the protected/no-arg version.

### Checkpoint A

- Confirm the WildFly run configuration deploys without a red error block.
- Open `requests.http` from Lab 1 and request `GET http://localhost:8080/api/books`.
- Expected response: `[]`.

## Part B — REST, validation, errors, and tests

### Implementation checklist

- Add `BookResource` and `MemberResource` following Chapter 2, part 5, then `LoanResource` with the contract's two loan endpoints.
- Keep each resource thin: parse parameters, delegate to a service, and shape the response. Review IntelliJ's Generate → Delegate output.
- Add `ValidationMapper` (Chapter 2, part 6.2) and `NotFoundMapper`; return `problem+json` so contract 400/404 bodies are centralized.
- Add `LoanService`:
  - `borrow(bookId, memberId)`: require an existing, available book and a member below the loan limit; otherwise throw an application exception mapped to 409.
  - `giveBack(loanId)`.

### Shared API contract (Labs 2–6)

| Method | Path | Success | Errors |
| --- | --- | --- | --- |
| GET | `/api/books` | 200 list | — |
| GET | `/api/books/{id}` | 200 | 404 |
| POST | `/api/books` | 201 + `Location` | 400 |
| PUT | `/api/books/{id}` | 200 | 400, 404 |
| DELETE | `/api/books/{id}` | 204 | 404 |
| GET / POST | `/api/members` | 200 / 201 | 400 |
| POST | `/api/loans` | 201 | 400, 404, 409 |
| POST | `/api/loans/{id}/return` | 200 | 404, 409 |

JSON shapes:

- Book: `{ "id", "title", "author", "isbn", "available" }`
- Member: `{ "id", "name", "email" }`
- Loan: `{ "id", "bookId", "memberId", "loanedAt", "returnedAt" }`

Business rules: each book can have at most one active loan; a member can have at most three active loans. Violations return 409. Every 4xx response uses `application/problem+json` with `type`, `title`, `status`, and validation errors where applicable.

The lab asks to save this table as `docs/api-contract.pdf`; this README records the contract until that PDF artifact is available.

### Contract smoke checks (`requests.http`)

Paste and send each request, then tick off the promised status. The first request must also return a `Location` response header.

```http
### create book 201
POST http://localhost:8080/api/books
Content-Type: application/json

{"title":"The Botany of Desire","author":"Michael Pollan","isbn":"9780375760396"}

### blank title 400
POST http://localhost:8080/api/books
Content-Type: application/json

{"title":"","author":"x","isbn":"9780375760396"}
```

### Black-box test notes

- Add JUnit 5 (`org.junit.jupiter:junit-jupiter:5.11.4`, test scope) to `pom.xml`; tests live in `src/test/java` and stay outside the WAR.
- Read the server base URL from `System.getProperty("api.base", "http://localhost:8080")` so tests can target different containers.
- Run tests from the IDE while WildFly stays running, with VM option `-Dapi.base=http://localhost:8080` (IntelliJ may create a JUnit run configuration named `JUnit - contract`).
- Terminal alternative from the lab: `docker compose up -d library-jakarta && mvn test -Dapi.base=http://localhost:8080`.
- These are black-box tests: send HTTP requests to the running server.

Minimum eight cases and expected results:

1. Create valid book: 201 + `Location`.
2. Blank title: 400.
3. Unknown ID: 404.
4. Delete book: 204.
5. Borrow available book: 201.
6. Borrow it twice: 409.
7. Fourth active loan for one member: 409.
8. Return loan: 200.

### Debugging checkpoint — “the framework calls you”

- Set a breakpoint on the first line of `LoanService.borrow` and debug the `borrow available book` JUnit contract test.
- Use Step Over (F8) twice and observe when the `@Logged` interceptor is entered.
- Note: **What ran before your code on this request?** Record one sentence after observing the call stack.
- Instructor note: if JUnit 5.11.4 is not the latest on Maven Central, another JUnit 5 version is acceptable; the API used (`@Test`, `assertEquals`) is stable.

### Solo checkpoint B

Complete from memory with AI closed:

- Name the two annotations that turn an empty title into a 400 with a `problem+json` body.
- State where each annotation sits (which class and package role).
- In one sentence, explain why a black-box test would still pass if WildFly were swapped for another runtime.
- Check your answers against Chapter 2, parts 6.2 and 7.

### Checkpoint B

- All eight contract tests pass in IntelliJ's test runner panel; capture a screenshot.
- Commit with message: `feat(jakarta): library API v1 with validation and tests`.

## Stretch goals

- Add an `@Observes` handler that logs `LoanCreated` events (Chapter 2, part 3.6); trigger it via `requests.http` and read the log line in the IDE Run window.
- Add a qualifier-based `NotificationSender` (`@Console`, `@Silent`) and inject each one in a test bean (Chapter 2, part 3.3).
- Use IntelliJ Refactor → Rename on one service method and watch the test run configuration fail, then fix it. This demonstrates “find usages” beyond grep.

## Deliverables

- Source in `jakarta/` and `docs/api-contract.pdf`.
- Test report: screenshot of the green test run and one capture of `mvn test` output from the terminal fallback.
- A two-paragraph note answering: **What did CDI save you from writing?**
- The three “Learn by breaking” error excerpts from the IDE console.

### Notes / questions

- Repositories are shared by all requests. What happens if two requests borrow the last copy at the same moment? Write down where the race is; transactions will address it in Lab 3.
