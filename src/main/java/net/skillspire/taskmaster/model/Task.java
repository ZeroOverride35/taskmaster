package net.skillspire.taskmaster.model;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    public boolean isOverdue(LocalDate today) {
    if (today == null) {
        throw new IllegalArgumentException("today must not be null");
    }
    if (completed || dueDate == null) {
        return false;
    }
    return dueDate.isBefore(today);
}

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", completed=" + completed +
                ", dueDate=" + dueDate +
                '}';
    

}


}
