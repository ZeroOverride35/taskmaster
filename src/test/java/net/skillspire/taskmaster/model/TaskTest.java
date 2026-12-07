package net.skillspire.taskmaster.model;
  
  import static org.junit.jupiter.api.Assertions.assertEquals;
  import static org.junit.jupiter.api.Assertions.assertFalse;
  import static org.junit.jupiter.api.Assertions.assertThrows;
  import static org.junit.jupiter.api.Assertions.assertTrue;
  
  import java.time.LocalDate;
  
  import org.junit.jupiter.api.BeforeEach;
  import org.junit.jupiter.api.Test;
  
  class TaskTest {
  
      // Fixed "today" so the tests give the same result on any day
      private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);
  
      private Task task;
  
      @BeforeEach
      void setUp() {
          task = new Task();
          task.setTitle("Sample task");
          task.setCompleted(false);
          task.setDueDate(TODAY.minusDays(1)); // due yesterday
      }
  
      @Test
      void test_isOverdue_dueYesterdayNotCompleted_returnsTrue() {
          assertTrue(task.isOverdue(TODAY));
      }
  
      @Test
      void test_isOverdue_dueToday_returnsFalse() {
          task.setDueDate(TODAY);
          assertFalse(task.isOverdue(TODAY));
      }
  
      @Test
      void test_isOverdue_dueYesterdayCompleted_returnsFalse() {
          task.setCompleted(true);
          assertFalse(task.isOverdue(TODAY));
      }
  
      @Test
      void test_isOverdue_noDueDate_returnsFalse() {
          task.setDueDate(null);
          assertFalse(task.isOverdue(TODAY));
      }
  
      @Test
      void test_isOverdue_nullToday_throwsIllegalArgumentException() {
          IllegalArgumentException ex = assertThrows(
                  IllegalArgumentException.class,
                  () -> task.isOverdue(null));
          assertEquals("today must not be null", ex.getMessage());
      }
    }