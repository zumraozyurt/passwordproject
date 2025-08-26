package loginapp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class TodoItem {
    private String task;
    private boolean done;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    // No-arg constructor for Gson (required for deserialization)
    public TodoItem() {
        this.createdAt = LocalDateTime.now();
        this.completedAt = null;
    }

    // Constructor with task only
    public TodoItem(String task) {
        this.task = task;
        this.done = false;
        this.createdAt = LocalDateTime.now();
        this.completedAt = null;
    }

    // Constructor with task and done state
    public TodoItem(String task, boolean done) {
        this.task = task;
        this.done = done;
        this.createdAt = LocalDateTime.now();
        this.completedAt = done ? LocalDateTime.now() : null;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
        if (done) {
            this.completedAt = LocalDateTime.now();
        } else {
            this.completedAt = null;
        }
    }

    public void toggleDone() {
        this.done = !this.done;
        if (this.done) {
            this.completedAt = LocalDateTime.now();
        } else {
            this.completedAt = null;
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    //displaying created date
    public String getCreatedAtFormatted() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return createdAt.format(formatter);
    }

    //displaying completed date (if done)
    public String getCompletedAtFormatted() {
        if (completedAt == null) return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return completedAt.format(formatter);
    }

    @Override
    public String toString() {
        String base = (done ? "[X] " : "[ ] ") + task + " (" + getCreatedAtFormatted() + ")";
        if (done && completedAt != null) {
            base += " - Completed: " + getCompletedAtFormatted();
        }
        return base;
    }

    // Equals and hash-code
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TodoItem)) return false;
        TodoItem that = (TodoItem) o;
        return done == that.done &&
                Objects.equals(task, that.task) &&
                Objects.equals(createdAt, that.createdAt) &&
                Objects.equals(completedAt, that.completedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(task, done, createdAt, completedAt);
    }
}
