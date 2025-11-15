package repository;

import models.TaskModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskRepo {

    private final Connection connection;

    private static final String GET_ALL_TASKS_SQL =
            "SELECT id, description, worker_id FROM task";

    private static final String GET_TASKS_BY_WORKER_SQL =
            "SELECT id, description, worker_id FROM task WHERE worker_id = ?";

    private static final String ADD_TASK_SQL =
            "INSERT INTO task (description, worker_id) VALUES (?, ?)";

    public TaskRepo(Connection connection) {
        this.connection = connection;
    }

    public List<TaskModel> getTasks() {
        List<TaskModel> tasks = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(GET_ALL_TASKS_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tasks.add(new TaskModel(
                        rs.getInt("id"),
                        rs.getString("description"),
                        rs.getInt("worker_id")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Failed to fetch tasks: " + e.getMessage());
        }

        return tasks;
    }

    public List<TaskModel> getTasksByWorkerId(int workerId) {
        List<TaskModel> tasks = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(GET_TASKS_BY_WORKER_SQL)) {
            ps.setInt(1, workerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tasks.add(new TaskModel(
                            rs.getInt("id"),
                            rs.getString("description"),
                            rs.getInt("worker_id")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to fetch tasks by worker: " + e.getMessage());
        }

        return tasks;
    }

    public boolean addTask(TaskModel task) {
        try (PreparedStatement ps = connection.prepareStatement(ADD_TASK_SQL)) {
            ps.setString(1, task.getDescription());
            ps.setInt(2, task.getWorker_id());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Failed to add task: " + e.getMessage());
            return false;
        }
    }
}
