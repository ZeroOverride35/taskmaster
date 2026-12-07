 # Taskmaster
  
  A Spring MVC task manager built with Spring Boot and Thymeleaf. Tasks are kept in an in-memory list, so they reset when the app restarts. The app runs on port 8090.
  
  ## How the project maps to MVC
  
  The **Model** is `Task.java` in the `model` package, the blueprint for a task's data (id, title, description, completed, due date). The **View** is the Thymeleaf templates in
  `src/main/resources/templates` (`tasks.html`, `task-form.html`, `task-detail.html`, `task-edit.html`, `task-not-found.html`), which only display the data they are handed. The
  **Controller** is `TaskController.java` in the `controller` package: it receives the browser's request, asks `TaskService` (the "clerk" in the `service` package, which holds the in-memory
  list of tasks) for the data, puts it in the Model, and returns the name of the view to show. For example, a request for `/tasks` goes browser -> `TaskController` -> `TaskService` -> list
  of `Task` objects, and then back through the controller to `tasks.html`, which is sent to the browser. The templates never touch the list directly, so the data, the logic and the pages can
  each change without breaking the others.