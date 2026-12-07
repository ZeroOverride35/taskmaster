package net.skillspire.taskmaster.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import net.skillspire.taskmaster.model.Task;
import net.skillspire.taskmaster.service.TaskService;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public String listTasks(@RequestParam(required = false) Boolean completed,
                            Model model) {
        model.addAttribute("tasks", taskService.findByCompleted(completed));
        return "tasks";
    }

    @PostMapping("/tasks")
    public String saveTask(@ModelAttribute Task task,
                           RedirectAttributes redirectAttributes) {
        taskService.add(task);
        redirectAttributes.addFlashAttribute("message", "Task added!");
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/new")
    public String showTaskForm(Model model) {
        model.addAttribute("task", new Task());
        return "task-form";
    }

    @GetMapping("/tasks/{id}")
    public String showTask(@PathVariable Long id, Model model) {
        Task task = taskService.findById(id);
        if (task == null) {
            return "task-not-found";
        }
        model.addAttribute("task", task);
        return "task-detail";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        taskService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Task deleted!");
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Task task = taskService.findById(id);
        if (task == null) {
            return "task-not-found";
        }
        model.addAttribute("task", task);
        return "task-edit";
    }

    @PostMapping("/tasks/{id}/edit")
    public String updateTask(@PathVariable Long id,
                             @ModelAttribute Task task,
                             RedirectAttributes redirectAttributes) {
        taskService.update(id, task);
        redirectAttributes.addFlashAttribute("message", "Task updated!");
        return "redirect:/tasks";
    }
}
