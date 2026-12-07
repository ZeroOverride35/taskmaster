package net.skillspire.taskmaster.controller;
  
  import static org.mockito.ArgumentMatchers.any;
  import static org.mockito.Mockito.verify;
  import static org.mockito.Mockito.when;
  import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
  import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
  import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
  import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
  import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
  import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
  import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
  
  import java.time.LocalDate;
  import java.util.List;
  
  import org.junit.jupiter.api.Test;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
  import org.springframework.test.context.bean.override.mockito.MockitoBean;
  import org.springframework.test.web.servlet.MockMvc;
  
  import net.skillspire.taskmaster.model.Task;
  import net.skillspire.taskmaster.service.TaskService;
  
  @WebMvcTest(TaskController.class)
  class TaskControllerTest {
  
      @Autowired
      private MockMvc mockMvc;
  
      @MockitoBean
      private TaskService taskService;
  
      @Test
      void test_listTasks_returnsTasksViewWithModel() throws Exception {
          when(taskService.findByCompleted(null)).thenReturn(List.of(newTask("Sample")));
  
          mockMvc.perform(get("/tasks"))
                  .andExpect(status().isOk())
                  .andExpect(view().name("tasks"))
                  .andExpect(model().attributeExists("tasks"));
      }
  
      @Test
      void test_showTask_missingId_returnsNotFoundView() throws Exception {
          when(taskService.findById(99L)).thenReturn(null);
  
          mockMvc.perform(get("/tasks/99"))
                  .andExpect(status().isOk())
                  .andExpect(view().name("task-not-found"));
      }
  
      @Test
      void test_saveTask_validForm_redirectsToListWithFlashMessage() throws Exception {
          mockMvc.perform(post("/tasks")
                          .param("title", "New task")
                          .param("description", "From a test")
                          .param("dueDate", "2026-12-10"))
                  .andExpect(status().is3xxRedirection())
                  .andExpect(redirectedUrl("/tasks"))
                  .andExpect(flash().attribute("message", "Task added!"));
  
          verify(taskService).add(any(Task.class));
      }
  
      @Test
      void test_deleteTask_redirectsToListWithFlashMessage() throws Exception {
          mockMvc.perform(post("/tasks/3/delete"))
                  .andExpect(status().is3xxRedirection())
                  .andExpect(redirectedUrl("/tasks"))
                  .andExpect(flash().attribute("message", "Task deleted!"));
  
          verify(taskService).delete(3L);
      }
  
      private Task newTask(String title) {
          Task task = new Task();
          task.setTitle(title);
          task.setDescription("test");
          task.setDueDate(LocalDate.of(2026, 12, 10));
          return task;
      }
  }