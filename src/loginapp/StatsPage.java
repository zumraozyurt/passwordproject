// StatsPage.java
package loginapp;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StatsPage extends JFrame {

    private JProgressBar progressBar;
    private JLabel totalTasksLabel;
    private JLabel doneTasksLabel;
    private JLabel percentageLabel;

    public StatsPage() {
        setTitle("Stats Page");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        totalTasksLabel = new JLabel("Total Tasks: 0", SwingConstants.CENTER);
        doneTasksLabel = new JLabel("Tasks Done: 0", SwingConstants.CENTER);
        percentageLabel = new JLabel("Completion: 0%", SwingConstants.CENTER);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);

        add(new JLabel("📝 Task Completion Stats", SwingConstants.CENTER));
        add(totalTasksLabel);
        add(doneTasksLabel);
        add(percentageLabel);
        add(progressBar);

        updateStats();

        setVisible(true);
    }

    private void updateStats() {
        List<Task> tasks = ToDoPage.getTasks();
        int total = tasks.size();
        long done = tasks.stream().filter(Task::isDone).count();

        totalTasksLabel.setText("Total Tasks: " + total);
        doneTasksLabel.setText("Tasks Done: " + done);

        int percent = total == 0 ? 0 : (int) ((done * 100) / total);
        percentageLabel.setText("Completion: " + percent + "%");
        progressBar.setValue(percent);
    }
}
