# Lab 2 notes

Only prompts that ask for notes or answers are collected here. Record observed console output while doing the exercises; do not treat expected outcomes below as observations.

## Part A

### CDI wiring and proxy constructor

`BookService` is an `@ApplicationScoped` bean with `@Logged`. CDI constructs/injects it with a `BookRepository`; `InMemoryBookRepository` is the `@ApplicationScoped` implementation. `@Inject` marks the constructor dependency injection point. `@Logged` binds the interceptor to the service.

The protected no-argument constructor lets CDI create a subclass proxy for the normal-scoped bean. It cannot be private because the proxy must be able to call it; the injectable constructor supplies the repository.

### Break-and-observe notes — fill in after running each break

- Second unqualified `BookRepository`: **Observed deployment error:** _pending_. **Did it appear only after an injection point used the interface?** _pending_.
- Remove `@ApplicationScoped` from the repository: **Observed data behavior across two POSTs and a GET:** _pending_. `@Dependent` means each injection point gets a dependent instance whose lifecycle follows its owner; it does not provide one shared application-wide repository instance.
- Make the `@Inject` constructor private: **Observed proxy creation error:** _pending_. Compare its exact wording with the protected/no-arg version: _pending_.

### Part A checkpoint

- Deployment result: _pending_ (record any server error if present).
- `GET /api/books` result: _pending_; expected `[]`.

## Part B

### Concurrency question

Where is the race if two requests borrow the last copy at once? **Answer:** between checking that the book is available and marking it unavailable/creating the loan. Without an atomic transaction or synchronization, both requests can pass the check before either records the loan.

### Debugging question

What ran before your code on the borrow request? **Answer to verify in the debugger:** the HTTP server and RESTEasy matched the request, performed parameter/body conversion and CDI proxy/interceptor dispatch before entering `LoanService.borrow`. Record the actual call-stack frames you see: _pending_.

### Solo checkpoint B

- Which two annotations turn an empty title into a 400 with a `problem+json` body, and where do they sit?

  `@NotBlank` on the `NewBook.title` record component rejects the empty value during bean validation. `@Valid` on the resource method's request-body parameter triggers validation. A `ValidationMapper` exception mapper converts the resulting validation exception to the shared `application/problem+json` response; the mapper is a JAX-RS provider, while the constraints are on the DTO.

- Why should the black-box test still pass if WildFly is replaced by another runtime?

  It tests the HTTP contract—requests, statuses, headers, and response bodies—rather than container internals, so any runtime implementing the same application behavior should satisfy it.

### Break-and-observe notes

- Create valid book: observed status and `Location`: _pending_.
- Blank title: observed status and problem body: _pending_.
- Three CDI “Learn by breaking” console excerpts: _pending; paste exact messages after running and undoing each break_.

### Checkpoint B

- Eight black-box tests: _pending; record run result_.
- Debugger sentence/call-stack evidence: _pending_.

