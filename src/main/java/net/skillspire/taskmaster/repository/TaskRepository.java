 package net.skillspire.taskmaster.repository;
  
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;  
import net.skillspire.taskmaster.model.Task;
  
  public interface TaskRepository extends JpaRepository<Task, Long> {
  
      List<Task> findByCompleted(boolean completed);
  
      List<Task> findByDueDateBefore(LocalDate date);
  }