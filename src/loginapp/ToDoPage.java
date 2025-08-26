// ToDoPage.java
package loginapp;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class ToDoPage extends JFrame {

    private static java.util.List<Task> tasks = new ArrayList<>();
    private DefaultListModel<Task> listModel;
    private JList<Task> taskJList;

    public ToDoPage() {
        setTitle("To-Do List");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        listModel = new DefaultListModel<>();
        taskJList = new JList<>(listModel);
        taskJList.setCellRenderer(new TaskCellRenderer());
        taskJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(taskJList);

        JTextField taskInput = new JTextField();
        JButton addButton = new JButton("Add Task");
        JButton removeButton = new JButton("Remove Selected");
        JButton toggleDoneButton = new JButton("Toggle Done");

        // Add
        addButton.addActionListener(e -> {
            String text = taskInput.getText().trim();
            if (!text.isEmpty()) {
                Task newTask = new Task(text);
                tasks.add(newTask);
                listModel.addElement(newTask);
                taskInput.setText("");
            }
        });

        // Remove
        removeButton.addActionListener(e -> {
            int selectedIndex = taskJList.getSelectedIndex();
            if (selectedIndex != -1) {
                tasks.remove(listModel.get(selectedIndex));
                listModel.remove(selectedIndex);
            }
        });

        // Toggle Done
        toggleDoneButton.addActionListener(e -> {
            int selectedIndex = taskJList.getSelectedIndex();
            if (selectedIndex != -1) {
                Task task = listModel.get(selectedIndex);
                task.setDone(!task.isDone());
                taskJList.repaint();
            }
        });

        JPanel inputPanel = new JPanel(new BorderLayout(5,5));
        inputPanel.add(taskInput, BorderLayout.CENTER);
        inputPanel.add(addButton, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(removeButton);
        buttonPanel.add(toggleDoneButton);

        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Custom renderer to show done tasks with a strike-through or different color
    private class TaskCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list,
                                                      Object value, int index,
                                                      boolean isSelected,
                                                      boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index,
                    isSelected, cellHasFocus);
            Task task = (Task) value;
            if (task.isDone()) {
                label.setText("<html><strike>" + task.getDescription() + "</strike></html>"); //strike-through
                label.setForeground(Color.GRAY);
            } else {
                label.setText(task.getDescription());
                label.setForeground(Color.BLACK);  //different color
            }
            return label;
        }
    }

    // Static method for StatsPage to access tasks
    public static java.util.List<Task> getTasks() {
        return tasks;
    }
}
