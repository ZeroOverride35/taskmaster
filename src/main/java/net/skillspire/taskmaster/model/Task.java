package net.skillspire.taskmaster.model;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;


public class Task {
    private Long id;
    private String title;
    private String description;
    private boolean completed;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dueDate;

    public Long getId() { return id;}
    public String getTitle() { return title;}
    public String getDescription() {return description;}
    public LocalDate getDueDate () { return dueDate;}
    public boolean isCompleted() {return completed;}

    public void setId (Long id) {
        this.id = id;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

}
