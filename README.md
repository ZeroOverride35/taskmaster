# Assignment 7: Spring AOP in Taskmaster

Branch: `assignment-7`. Service and repository code are unchanged. All behavior is added by aspects in `net.skillspire.taskmaster.aspect`.

## Setup

I added `spring-boot-starter-aspectj` to `pom.xml`. In Spring Boot 4 this is the renamed version of `spring-boot-starter-aop`. It has no `<version>` because the Spring Boot parent chooses it.

## Key terms (with an example from Taskmaster)

| Term | In my own words | Where it is in my project |
|---|---|---|
| **Aspect** | A class that holds extra behavior I want to apply to many methods, so I do not copy it into each one. | `LoggingAspect`, marked `@Aspect` and `@Component`. |
| **Join point** | A method call that advice is able to attach to. | The call `taskService.update(...)`. |
| **Advice** | The "when and what": the code that runs and the moment it runs. | `logBefore(...)` with `@Before`, which logs the method name and arguments. |
| **Pointcut** | The "which": the expression that picks the methods. | `Pointcuts.SERVICE_METHODS`, which selects every method of `TaskService`. |
| **Weaving** | Spring connecting the aspect to the target methods, at startup, by wrapping the bean in a proxy. | Spring wraps `TaskService` in a proxy, so the call from the controller goes through the aspect first. |

## The five advice types

| Advice | When it runs | Used in my project |
|---|---|---|
| `@Before` | Before the method starts. It can stop the call by throwing. | `LoggingAspect.logBefore`, `ValidationAspect.validateId` |
| `@AfterReturning` | Only if the method finishes normally. It can read the return value. | `LoggingAspect.logAfterReturning` |
| `@AfterThrowing` | Only if the method throws. It can read the exception. | `LoggingAspect.logAfterThrowing` |
| `@After` | Always, after success or failure. | Not used. |
| `@Around` | Wraps the whole call. I start the method myself with `proceed()` and must return the result. | `PerformanceAspect.measureExecutionTime` |

## The three aspects

- **LoggingAspect** (service layer): `@Before` logs the method name and arguments, `@AfterReturning` logs the returned value, `@AfterThrowing` logs the exception type and message. It only observes: after it logs an exception, the exception still continues to the caller.
- **PerformanceAspect** (repository layer): `@Around` records the time, calls `pjp.proceed()`, records the time again, logs `<method> took <n> ms`, and returns the result. It needs to return the result because it wraps the call. With a `void` return the caller would get `null`.
- **ValidationAspect** (service layer): `@Before` throws `IllegalArgumentException` when a `Long` or `long` parameter is `null` or negative. It checks the declared parameter types with `MethodSignature.getParameterTypes()`. A plain `instanceof Long` check would miss a `null` id, and it could not tell a null `Long` from a null `Boolean` (for example `findByCompleted(null)`, which is allowed). The id `0` is allowed because the assignment says null or negative.

## Reusable pointcuts

The pointcut expressions live in one class, `Pointcuts`, as `public static final String` constants (`SERVICE_METHODS`, `REPOSITORY_METHODS`). Advice refers to them as `@Before(Pointcuts.SERVICE_METHODS)`, so the expression strings are never copied.

My first version used `@Pointcut` methods in a shared `@Aspect` class and referenced them from other aspects as `Pointcuts.serviceMethods()`. It did not error, but the aspect silently did nothing. I confirmed with a test that writing the `execution(...)` expression directly in `@Before` worked. I switched to String constants, which fixed it.

## Proxy rule I learned

Advice runs only when a call comes from outside the class, through the proxy. A call such as `this.findAll()` from inside `TaskService` hits the real object and skips the advice. That is why my log shows `findByCompleted` but not the inner `findAll`.

## Console output (see `console output.txt`)

Normal run (add a task, then list):

```
Calling add with [Task{id=null, title='test', ...}]
save took 410 ms
add returned Task{id=1, title='test', ...}
Calling findByCompleted with [null]
findAll took 439 ms
findByCompleted returned [Task{id=1, ...}]
```

Exception run (`/tasks/-1`):

```
Calling findById with [-1]
findById threw IllegalArgumentException: Invalid ID in findById: -1 (must not be null or negative)
```

There is no `PerformanceAspect` line in the exception run. The validation fails in the service layer, so the repository is never called. The first call after startup was slow (3173 ms) because JPA and H2 were warming up.