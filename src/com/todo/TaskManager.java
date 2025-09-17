package src.com.todo;

import java.util.Date;

import javax.swing.DefaultListModel;
import src.com.todo.model.Task;

public class TaskManager {
    private DefaultListModel<Task> taskListModel; // stores Task objects

    public TaskManager() {
        taskListModel = new DefaultListModel<>();
    }

    // return list model
    public DefaultListModel<Task> getTaskListModel() {
        return taskListModel;
    }

    // add a new task
    public void addTask(Task task) {
        taskListModel.addElement(task);
    }

    // update task details at given index
    public void updateTask(int index, String newDescription, Date newDeadline) {
        if (index >= 0 && index < taskListModel.size()) {
            Task t = taskListModel.get(index);
            t.setDescription(newDescription);
            t.setDeadline(newDeadline);
            taskListModel.set(index, t); // refresh in list model
        }
    }

    // delete a task by index
    public void deleteTask(int index) {
        if (index >= 0 && index < taskListModel.size()) {
            taskListModel.remove(index);
        }
    }

    // clear all tasks
    public void clearTasks() {
        taskListModel.clear();
    }

    // check if empty
    public boolean isEmpty() {
        return taskListModel.isEmpty();
    }

    // get task at index
    public Task getTask(int index) {
        if (index >= 0 && index < taskListModel.size()) {
            return taskListModel.get(index);
        }
        return null;
    }

    // swap tasks (for drag & drop reordering)
    public void swapTasks(int i, int j) {
        if (i >= 0 && j >= 0 && i < taskListModel.size() && j < taskListModel.size()) {
            Task temp = taskListModel.get(i);
            taskListModel.set(i, taskListModel.get(j));
            taskListModel.set(j, temp);
        }
    }
}
