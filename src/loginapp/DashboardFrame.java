package loginapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;

public class DashboardFrame extends JFrame {

    private final User user;
    private final UserStorage userStorage;

    private final DefaultListModel<TodoItem> todoListModel;
    private final JList<TodoItem> todoList;
    private final JTextField newTaskField;
    private final JButton addButton;
    private final JButton removeButton;
    private final JButton logoutButton;
    private final JLabel welcomeLabel;

    // Stats components
    private final JProgressBar progressBar;
    private final JLabel statsLabel;

    // Sorting and filtering controls
    private JComboBox<String> sortComboBox;
    private JComboBox<String> filterComboBox;

    public DashboardFrame(User user) {
        this.user = user;
        this.userStorage = StorageManager.getUserStorage();

        setTitle("Dashboard - " + user.getUsername() + " (Level " + user.getLevel() + ")");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        welcomeLabel = new JLabel("Welcome, " + user.getUsername() + "!" + user.getLevel());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        sortComboBox = new JComboBox<>(new String[]{"Newest First", "Oldest First", "Status (Done First)"});
        filterComboBox = new JComboBox<>(new String[]{"All Tasks", "Done Only", "Undone Only"});

        controlPanel.add(new JLabel("Sort by:"));
        controlPanel.add(sortComboBox);
        controlPanel.add(new JLabel("Filter:"));
        controlPanel.add(filterComboBox);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(welcomeLabel);
        topPanel.add(controlPanel);

        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        // To-Do List Panel
        JPanel todoPanel = new JPanel(new BorderLayout(10, 10));
        todoListModel = new DefaultListModel<>();

        todoList = new JList<>(todoListModel);
        todoList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        todoList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(todoList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Your To-Do List"));
        todoPanel.add(scrollPane, BorderLayout.CENTER);

        //completion date
        todoList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (value instanceof TodoItem) {
                    TodoItem item = (TodoItem) value;
                    String text;
                    if (item.isDone()) {
                        text = "<html><b>[X]</b> " + item.getTask() +
                               " <i>(Created: " + item.getCreatedAtFormatted() + ")</i>";
                    } else {
                        text = "[ ] " + item.getTask() + " (Created: " + item.getCreatedAtFormatted() + ")";
                    }
                    if (item.isDone() && item.getCompletedAt() != null) {
                        text += "<br><font color='gray'>Completed: " + item.getCompletedAtFormatted() + "</font>";
                    }
                    setText(text);
                }
                return this;
            }
        });

        // Bottom panel input + buttons
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        newTaskField = new JTextField();
        newTaskField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        bottomPanel.add(newTaskField, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        addButton = new JButton("Add Task");
        removeButton = new JButton("Remove Selected");
        logoutButton = new JButton("Logout");
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(logoutButton);

        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        todoPanel.add(bottomPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("To-Do List", todoPanel);

        // Stats Panel
        JPanel statsPanel = new JPanel(new BorderLayout(10, 10));
        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statsPanel.add(statsLabel, BorderLayout.NORTH);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        statsPanel.add(progressBar, BorderLayout.CENTER);

        tabbedPane.addTab("Stats", statsPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addTask());
        removeButton.addActionListener(e -> removeSelectedTask());
        logoutButton.addActionListener(e -> logout());
        newTaskField.addActionListener(e -> addTask());

        // Sorting and filtering listeners
        sortComboBox.addActionListener(e -> updateTodoListDisplay());
        filterComboBox.addActionListener(e -> updateTodoListDisplay());

        // Double-click toggles done
        todoList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = todoList.locationToIndex(evt.getPoint());
                    if (index >= 0) {
                        TodoItem item = todoListModel.getElementAt(index);
                        item.toggleDone();

                        // Save changes
                        userStorage.updateUser(user);

                        // Refresh list, stats, and level display
                        updateTodoListDisplay();
                        updateStats();
                        updateLevelDisplay();
                    }
                }
            }
        });

        // Initial load
        updateTodoListDisplay();
        updateStats();
        updateLevelDisplay();

        setVisible(true);
    }

    // Refresh list model with sorting & filtering
    private void updateTodoListDisplay() {
        List<TodoItem> allTodos = user.getTodoList();

        // Filter
        String filter = (String) filterComboBox.getSelectedItem();
        List<TodoItem> filtered = allTodos.stream()
            .filter(todo -> {
                if ("Done Only".equals(filter)) return todo.isDone();
                if ("Undone Only".equals(filter)) return !todo.isDone();
                return true;
            })
            .collect(Collectors.toList());

        // Sort
        String sort = (String) sortComboBox.getSelectedItem();
        Comparator<TodoItem> comparator;

        if ("Newest First".equals(sort)) {
            comparator = Comparator.comparing(TodoItem::getCreatedAt).reversed();
        } else if ("Oldest First".equals(sort)) {
            comparator = Comparator.comparing(TodoItem::getCreatedAt);
        } else if ("Status (Done First)".equals(sort)) {
            comparator = Comparator.comparing(TodoItem::isDone).reversed();
        } else {
            comparator = Comparator.comparing(TodoItem::getCreatedAt).reversed();
        }

        filtered.sort(comparator);

        // Update
        todoListModel.clear();
        for (TodoItem item : filtered) {
            todoListModel.addElement(item);
        }
    }

    private void addTask() {
        String taskText = newTaskField.getText().trim();
        if (taskText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        TodoItem newItem = new TodoItem(taskText);

        user.addTask(newItem);
        userStorage.updateUser(user);

        newTaskField.setText("");
        newTaskField.requestFocus();

        updateTodoListDisplay();
        updateStats();
        updateLevelDisplay();
    }

    private void removeSelectedTask() {
        int selectedIndex = todoList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to remove.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove the selected task?",
                "Confirm Remove",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        TodoItem toRemove = todoListModel.getElementAt(selectedIndex);

        user.getTodoList().remove(toRemove);
        userStorage.updateUser(user);

        updateTodoListDisplay();
        updateStats();
        updateLevelDisplay();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    // Update stats panel with completion percentage
    private void updateStats() {
        List<TodoItem> todos = user.getTodoList();
        if (todos.isEmpty()) {
            progressBar.setValue(0);
            statsLabel.setText("No tasks available.");
            return;
        }

        long doneCount = todos.stream().filter(TodoItem::isDone).count();
        int percent = (int) ((doneCount * 100) / todos.size());

        progressBar.setValue(percent);
        statsLabel.setText("Task completion: " + percent + "% (" + doneCount + " of " + todos.size() + " done)");
    }

    //method to update title and welcome label with level info
    private void updateLevelDisplay() {
        int level = user.getLevel();
        setTitle("Dashboard - " + user.getUsername() + " (Level " + level + ")");
        welcomeLabel.setText("Welcome, " + user.getUsername() + "! Level " + level);
    }
}
