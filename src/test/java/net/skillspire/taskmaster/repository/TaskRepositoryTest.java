 package net.skillspire.taskmaster.repository;
  
  import static org.junit.jupiter.api.Assertions.assertEquals;
  import static org.junit.jupiter.api.Assertions.assertTrue;
  
  import java.time.LocalDate;
  import java.util.List;
  
  import org.junit.jupiter.api.BeforeEach;
  import org.junit.jupiter.api.Test;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
  
  import net.skillspire.taskmaster.model.Task;
  
  @DataJpaTest
  class TaskRepositoryTest {
  
      @Autowired
      private TaskRepository taskRepository;
  
      @BeforeEach
      void setUp() {
          taskRepository.save(newTask("Open early", LocalDate.of(2026, 12, 5), false));
          taskRepository.save(newTask("Done middle", LocalDate.of(2026, 12, 10), true));
          taskRepository.save(newTask("Open late", LocalDate.of(2026, 12, 20), false));
      }
  
      @Test
      void test_findByCompleted_true_returnsOnlyCompletedTasks() {
          List<Task> result = taskRepository.findByCompleted(true);
  
          assertEquals(1, result.size());
          assertEquals("Done middle", result.get(0).getTitle());
      }
  
      @Test
      void test_findByCompleted_false_returnsOnlyOpenTasks() {
          List<Task> result = taskRepository.findByCompleted(false);
  
          assertEquals(2, result.size());
          assertTrue(result.stream().noneMatch(Task::isCompleted));
      }
  
      @Test
      void test_findByDueDateBefore_returnsOnlyStrictlyEarlierTasks() {
          List<Task> result = taskRepository.findByDueDateBefore(LocalDate.of(2026, 12, 10));
  
          assertEquals(1, result.size());
          assertEquals("Open early", result.get(0).getTitle());
      }
  
      private Task newTask(String title, LocalDate dueDate, boolean completed) {
          Task task = new Task();
          task.setTitle(title);
          task.setDescription("test");
          task.setDueDate(dueDate);
          task.setCompleted(completed);
          return task;
      }
  }