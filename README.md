 # Taskmaster
  
  A Spring MVC task manager built with Spring Boot and Thymeleaf. Tasks are kept in an in-memory list, so they reset when the app restarts. The app runs on port 8090.
  
  ## How the project maps to MVC
  
  The **Model** is `Task.java` in the `model` package, the blueprint for a task's data (id, title, description, completed, due date). The **View** is the Thymeleaf templates in
  `src/main/resources/templates` (`tasks.html`, `task-form.html`, `task-detail.html`, `task-edit.html`, `task-not-found.html`), which only display the data they are handed. The
  **Controller** is `TaskController.java` in the `controller` package: it receives the browser's request, asks `TaskService` (the "clerk" in the `service` package, which holds the in-memory
  list of tasks) for the data, puts it in the Model, and returns the name of the view to show. For example, a request for `/tasks` goes browser -> `TaskController` -> `TaskService` -> list
  of `Task` objects, and then back through the controller to `tasks.html`, which is sent to the browser. The templates never touch the list directly, so the data, the logic and the pages can
  each change without breaking the others.
  
  ## Tests (Assignment 2)
  
  Run all tests with `.\mvnw.cmd test`. There are 17 test methods in 4 classes, plus the generated `TaskmasterApplicationTests` that checks the app starts (18 total, all passing).
  
  | Test class | Layer | What it covers |
  |---|---|---|
  | `TaskTest` (5 tests) | Plain JUnit 5, no Spring | `Task.isOverdue(LocalDate today)`: due yesterday and not done is overdue; due today is not overdue; a completed task is never overdue;
  no due date is not overdue; a `null` today throws `IllegalArgumentException`. Uses `@BeforeEach`, `assertTrue`/`assertFalse`, `assertEquals`, `assertThrows`. |
  | `TaskRepositoryTest` (3 tests) | `@DataJpaTest` with in-memory H2 | The custom queries `findByCompleted` (true and false) and `findByDueDateBefore` (strictly earlier dates only). |
  | `TaskServiceTest` (5 tests) | Mockito (`@Mock`, `@InjectMocks`) | `TaskService` with a mocked `TaskRepository`: `findAll`, `findById` for a missing id, `update` copies the fields and
  saves, `update` on a missing id throws `NoSuchElementException` and never saves, `findByCompleted(null)` returns everything. Uses `when(...).thenReturn(...)` and `verify(...)`. |
  | `TaskControllerTest` (4 tests) | `@WebMvcTest` + `MockMvc` + `@MockitoBean` | `GET /tasks` returns the `tasks` view with a `tasks` model attribute; `GET /tasks/99` shows the
  `task-not-found` view; `POST /tasks` redirects to `/tasks` with the "Task added!" flash message; `POST /tasks/3/delete` redirects with "Task deleted!". |
  
  Each test sets up its own data (`@BeforeEach` or inside the test), `@DataJpaTest` rolls back after every test, and the service and controller tests use mocks, so no test depends on
  another.