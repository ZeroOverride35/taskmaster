package net.skillspire.taskmaster.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import net.skillspire.taskmaster.model.Task;
import net.skillspire.taskmaster.repository.TaskRepository;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void test_findAll_returnsWhatTheRepositoryReturns() {
        List<Task> tasks = List.of(newTask("A"), newTask("B"));
        when(taskRepository.findAll()).thenReturn(tasks);

        List<Task> result = taskService.findAll();

        assertEquals(2, result.size());
        verify(taskRepository).findAll();
    }

    @Test
    void test_findById_missingId_returnsNull() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(taskService.findById(99L));
    }

    @Test
    void test_update_existingTask_copiesFieldsAndSaves() {
        Task existing = newTask("Old title");
        Task updated = newTask("New title");
        updated.setCompleted(true);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));

        taskService.update(1L, updated);

        assertEquals("New title", existing.getTitle());
        assertEquals(true, existing.isCompleted());
        verify(taskRepository).save(existing);
    }

    @Test
    void test_update_missingTask_throwsNoSuchElementException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        NoSuchElementException ex = assertThrows(
                NoSuchElementException.class,
                () -> taskService.update(99L, newTask("Anything")));
        assertEquals("Task not found: 99", ex.getMessage());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void test_findByCompleted_null_returnsAllTasksWithoutFiltering() {
        when(taskRepository.findAll()).thenReturn(List.of(newTask("A")));

        List<Task> result = taskService.findByCompleted(null);

        assertEquals(1, result.size());
        verify(taskRepository, never()).findByCompleted(anyBoolean());
    }

    @ParameterizedTest(name = "add() rejects blank title [{0}]")
    @NullSource
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void test_add_blankTitle_throwsIllegalArgumentException(String title) {
        Task task = newTask(title);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.add(task));
        assertEquals("title must not be blank", ex.getMessage());
        verify(taskRepository, never()).save(any());
    }

    private Task newTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("test");
        task.setDueDate(LocalDate.of(2026, 12, 10));
        return task;
    }

    @Test
void test_add_validTitle_doesNotThrowAndSaves() {
    Task task = newTask("Write report");
    when(taskRepository.save(task)).thenReturn(task);

    assertDoesNotThrow(() -> taskService.add(task));
    verify(taskRepository).save(task);
}

}
