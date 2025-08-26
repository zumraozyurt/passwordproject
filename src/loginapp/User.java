package loginapp;


import java.util.ArrayList;
import java.util.List;

public class User {
    private String username;
    private String passwordHash; // Store hashed password
    private List<TodoItem> todoList;

    public User() {
        // No-arg constructor for JSON deserialization
    }

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.todoList = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public List<TodoItem> getTodoList() {
        return todoList;
    }

    public void setTodoList(List<TodoItem> todoList) {
        this.todoList = todoList;
    }

    // Add a task
    public void addTask(TodoItem task) {
        todoList.add(task);
    }
    
    public int getLevel() {
        long doneCount = todoList.stream().filter(TodoItem::isDone).count();
        return (int)(doneCount / 5) + 1;
    }

}
