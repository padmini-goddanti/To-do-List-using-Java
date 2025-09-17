package src.com.todo;

import javax.swing.*;

import src.com.todo.model.Task;
import java.util.Date;

import java.awt.*;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.StringSelection;
import java.time.format.DateTimeParseException;

public class TodoApp {
    private TaskManager taskManager;

    public TodoApp() {
        taskManager = new TaskManager();

        // Frame
        JFrame frame = new JFrame("To-Do List");
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // Input fields
        JTextField taskInput = new JTextField(15);
        SpinnerDateModel model = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner deadlineSpinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(deadlineSpinner, "yyyy-MM-dd");
        deadlineSpinner.setEditor(editor);

        JButton addButton = new JButton("+ Add Task");

        JList<Task> taskList = new JList<>(taskManager.getTaskListModel());
        taskList.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        taskList.setFixedCellHeight(35);

        taskList.setDragEnabled(true);
        taskList.setDropMode(DropMode.INSERT);
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setTransferHandler(new TransferHandler() {
            private int fromIndex = -1;

            @Override
            public int getSourceActions(JComponent c) {
                return MOVE;
            }

            @Override
            protected Transferable createTransferable(JComponent c) {
                fromIndex = taskList.getSelectedIndex();
                Task task = taskList.getSelectedValue();
                return new StringSelection(task.toString());
            }

            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDrop();
            }

            @Override
            public boolean importData(TransferSupport support) {
                try {
                    JList.DropLocation dl = (JList.DropLocation) support.getDropLocation();
                    int toIndex = dl.getIndex();

                    if (fromIndex != -1 && toIndex != -1 && fromIndex != toIndex) {
                        DefaultListModel<Task> model = taskManager.getTaskListModel();
                        Task task = model.getElementAt(fromIndex);

                        model.remove(fromIndex);
                        if (toIndex > fromIndex) {
                            toIndex--;
                        }
                        model.add(toIndex, task);
                        taskList.setSelectedIndex(toIndex);
                        return true;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });

        taskList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(value.getDescription() + "   |   " + value.getDeadline());
            label.setOpaque(true);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            if (isSelected) {
                label.setBackground(new Color(100, 149, 237));
                label.setForeground(Color.WHITE);
            } else {
                label.setBackground(index % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                label.setForeground(new Color(50, 50, 50));
            }
            return label;
        });

        JScrollPane scrollPane = new JScrollPane(taskList);

        // Buttons
        JButton deleteButton = new JButton("Delete Task");
        JButton clearButton = new JButton("Clear All");

        // Panels
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Task:"));
        inputPanel.add(taskInput);
        inputPanel.add(new JLabel("Deadline:"));
        inputPanel.add(deadlineSpinner);
        inputPanel.add(addButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        // Layout
        frame.setLayout(new BorderLayout(10, 10));
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        // Add button
        addButton.addActionListener(e -> {
            String taskText = taskInput.getText().trim();

            if (taskText.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Task cannot be empty!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Date selectedDate = (Date) deadlineSpinner.getValue();
                Date today = new Date();
                Task task = new Task(taskText, selectedDate);
                if (selectedDate.before(today)) {
                    JOptionPane.showMessageDialog(frame,
                            "Deadline cannot be in the past!",
                            "Invalid Date",
                            JOptionPane.ERROR_MESSAGE);
                    return; // stop adding
                }
                taskManager.addTask(task);

                taskInput.setText("");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid date format! Use YYYY-MM-DD", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Delete button
        deleteButton.addActionListener(e -> {
            int index = taskList.getSelectedIndex();
            if (index != -1) {
                taskManager.deleteTask(index);
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a task to delete.", "Warning",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        // Clear button
        clearButton.addActionListener(e -> {
            if (!taskManager.isEmpty()) {
                int confirm = JOptionPane.showConfirmDialog(frame, "Clear all tasks?", "Confirm",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    taskManager.clearTasks();
                }
            }
        });

        // Edit task on double-click
        taskList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = taskList.locationToIndex(evt.getPoint());
                    if (index != -1) {
                        Task task = taskManager.getTaskListModel().get(index);

                        JTextField editDescription = new JTextField(task.getDescription());
                        SpinnerDateModel editModel = new SpinnerDateModel(new Date(), new Date(), null,
                                java.util.Calendar.DAY_OF_MONTH);
                        JSpinner editDeadlineSpinner = new JSpinner(editModel);
                        JSpinner.DateEditor editEditor = new JSpinner.DateEditor(editDeadlineSpinner, "yyyy-MM-dd");
                        editDeadlineSpinner.setEditor(editEditor);

                        JPanel panel = new JPanel(new GridLayout(2, 2));
                        panel.add(new JLabel("Description:"));
                        panel.add(editDescription);
                        panel.add(new JLabel("Deadline:"));
                        panel.add(editDeadlineSpinner);

                        int result = JOptionPane.showConfirmDialog(frame, panel,
                                "Edit Task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                        if (result == JOptionPane.OK_OPTION) {
                            try {
                                Date newDate = (Date) editDeadlineSpinner.getValue();

                                if (newDate != null) {
                                    task.setDescription(editDescription.getText().trim());
                                    task.setDeadline(newDate);

                                    taskManager.getTaskListModel().set(index, task);
                                } else {
                                    JOptionPane.showMessageDialog(frame, "Please select a valid date!",
                                            "Error", JOptionPane.ERROR_MESSAGE);
                                }
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(frame, "Error while updating task!",
                                        "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                }
            }
        });

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TodoApp::new);
    }
}
