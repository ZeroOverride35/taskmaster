 package net.skillspire.taskmaster.service;
  
  import java.time.LocalDate;
  import java.util.ArrayList;
  import java.util.List;
  
  import org.springframework.stereotype.Service;
  
  import net.skillspire.taskmaster.model.Task;
  
  @Service
  public class TaskService {
  
      private final List<Task> tasks = new ArrayList<>();
      private Long nextId = 1L;
  
      public TaskService() {
          Task first = new Task();
          first.setTitle("Finish Assignment 5");
          first.setDescription("Build the list page");
          first.setDueDate(LocalDate.of(2026, 12, 10));
          add(first);
  
          Task second = new Task();
          second.setTitle("Review Spring Boot notes");
          second.setDescription("Go over @Service and dependency injection");
          second.setDueDate(LocalDate.of(2026, 12, 12));
          add(second);
      }
  
      public Task add(Task task) {
          task.setId(nextId);
          nextId++;
          tasks.add(task);
          return task;
      }
  
      public List<Task> findAll() {
          return new ArrayList<>(tasks);
      }

      public Task findById(Long id) {
    for (Task task : tasks) {
        if (task.getId().equals(id)) {
            return task;
        }
    }
    return null;
}
public void delete(Long id) {
    tasks.removeIf(task -> task.getId().equals(id));
}
public void update(Long id, Task updated) {
    Task task = findById(id);
    if (task != null) {
        task.setTitle(updated.getTitle());
        task.setDescription(updated.getDescription());
        task.setDueDate(updated.getDueDate());
        task.setCompleted(updated.isCompleted());
    }
}
public List<Task> findByCompleted(Boolean completed) {
    if (completed == null) {
        return findAll();
    }
    List<Task> result = new ArrayList<>();
    for (Task task : tasks) {
        if (task.isCompleted() == completed) {
            result.add(task);
        }
    }
    return result;
}

  }