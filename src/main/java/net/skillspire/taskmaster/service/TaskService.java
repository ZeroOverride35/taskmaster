package net.skillspire.taskmaster.service;
  
import java.util.List;
import java.util.NoSuchElementException;  
import org.springframework.stereotype.Service;
import net.skillspire.taskmaster.model.Task;
import net.skillspire.taskmaster.repository.TaskRepository;
  
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task add(Task task) {
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        return taskRepository.save(task);
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }
  
    public Task findById(Long id) {
          return taskRepository.findById(id).orElse(null);
      }
  
      public void delete(Long id) {
          taskRepository.deleteById(id);
      }
  
      public void update(Long id, Task updated) {
          Task task = taskRepository.findById(id)
                  .orElseThrow(() -> new NoSuchElementException("Task not found: " + id));
          task.setTitle(updated.getTitle());
          task.setDescription(updated.getDescription());
          task.setDueDate(updated.getDueDate());
          task.setCompleted(updated.isCompleted());
          taskRepository.save(task);
      }
  
      public List<Task> findByCompleted(Boolean completed) {
          if (completed == null) {
              return findAll();
          }
          return taskRepository.findByCompleted(completed);
      }
  }