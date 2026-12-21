package net.skillspire.taskmaster.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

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

    @ParameterizedTest(name = "due {0} day(s) from today, completed={1} -> overdue={2}")
    @CsvSource({
        "-1, false, true",
        " 0, false, false",
        " 1, false, false",
        "-1, true,  false",
        " 0, true,  false",
        " 1, true,  false"
    })
    void isOverdue_variousInputs(int daysFromToday, boolean completed, boolean expected) {
        task.setDueDate(TODAY.plusDays(daysFromToday));
        task.setCompleted(completed);
        assertEquals(expected, task.isOverdue(TODAY));
    }

    static Stream<Arguments> taskScenarios() {
        return Stream.of(
            Arguments.of("open and overdue",    taskWith(TODAY.minusDays(1),  false), true),
            Arguments.of("open, no due date",   taskWith(null,                false), false),
            Arguments.of("done, long overdue",  taskWith(TODAY.minusDays(30), true),  false),
            Arguments.of("open, due next year", taskWith(TODAY.plusYears(1),  false), false)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("taskScenarios")
    void isOverdue_taskScenarios(String scenario, Task task, boolean expected) {
        assertEquals(expected, task.isOverdue(TODAY));
    }

    private static Task taskWith(LocalDate dueDate, boolean completed) {
        Task task = new Task();
        task.setTitle("Scenario task");
        task.setDueDate(dueDate);
        task.setCompleted(completed);
        return task;
    }
}
