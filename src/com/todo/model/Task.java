package src.com.todo.model;

import java.time.LocalDate;
import java.util.Date;

public class Task {
    private String description;
    private Date deadline;

    // public Task(String description, LocalDate deadlineText) {
    // this.description = description;
    // this.deadline = deadlineText;
    // }
    public Task(String description, Date deadlineText) {
        this.description = description;
        this.deadline = deadlineText;
    }

    public String getDescription() {
        return description;
    }

    public Date getDeadline() {
        return deadline;
    }

    @Override
    public String toString() {
        return description + "  |  ⏳ " + deadline;
    }

    public void setDescription(String newDescription) {
        this.description = newDescription;
    }

    public void setDeadline(Date newDeadline) {
        this.deadline = newDeadline;
    }
}
