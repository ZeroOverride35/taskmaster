 ## Assignment 9: Advanced Unit Testing
  
  All tests live in `TaskTest` and `TaskServiceTest`. The full suite (`.\mvnw test`) runs 34 tests with 0 failures.
  
  ### Parameterized tests
  
  - **`@CsvSource`, `Task.isOverdue` (`TaskTest`).** Six rows combine the due date (1 day before today, today, 1 day after) with `completed` true/false. I used day offsets from a fixed `TODAY` so the
  results are the same on any day. The "due today" row is the boundary case: `dueDate.isBefore(today)` returns false for equal dates, so a task due today is not overdue. The `completed=true` rows check
  that a finished task is never overdue, even when its due date has passed. One test method now replaces what would be six copy-pasted `@Test` methods, and if the setup changes I only edit one place.
  
  - **`@ValueSource` + `@NullSource`, `TaskService.add` (`TaskServiceTest`).** The inputs are bad titles: `null`, `""`, `" "`, `"   "` and a tab. The empty and whitespace-only values are edge cases
  because `isEmpty()` would let them through and only `isBlank()` catches them. `@ValueSource` cannot hold `null`, so `@NullSource` adds that case as a separate run.
  
  - **`@MethodSource`, `Task.isOverdue` with `Task` objects (`TaskTest`).** Four named scenarios: open and overdue, open with no due date, done and long overdue, open and due next year. I used
  `@MethodSource` because `@CsvSource` only accepts constant text in an annotation and cannot hold `Task` objects built at runtime (including one with a `null` due date).
  
  ### Exception tests
  
  - `Task.isOverdue(null)` throws `IllegalArgumentException` with the message `"today must not be null"`.
  - `TaskService.update(99L, ...)` for a missing task throws `NoSuchElementException` with the message `"Task not found: 99"`, and `save` is never called.
  - `TaskService.add(...)` with a blank or `null` title throws `IllegalArgumentException` with the message `"title must not be blank"`, and `save` is never called.
  - `assertDoesNotThrow` confirms that `add(...)` with a valid title (`"Write report"`) does not throw and saves the task. I used it instead of a bare call so the test states its intent and gives a
  clear failure message if an exception appears.
  
  In each `assertThrows` test I capture the exception and check both its type and its message. The lambda `() -> ...` is required so the call runs inside `assertThrows`, where the exception can be
  caught.
  
  ### Change to production code
  
  I added a guard at the start of `TaskService.add()`: if the title is `null` or blank, it throws `IllegalArgumentException("title must not be blank")`. `TaskService` previously had only one method
  that threw an exception (`update`), and the assignment needs at least two service-layer exception tests. The `null` check comes first, so `isBlank()` is never called on `null`.