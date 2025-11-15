package repository;

import models.WorkerModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkerRepo {

    private final Connection connection;

    private static final String GET_ALL_WORKERS_SQL =
            "SELECT id, name, surname, position, department_id FROM worker";

    private static final String GET_WORKERS_BY_DEPARTMENT_SQL =
            "SELECT id, name, surname, position, department_id FROM worker WHERE department_id = ?";

    private static final String REMOVE_WORKER_SQL =
            "DELETE FROM worker WHERE id = ?";

    public WorkerRepo(Connection connection) {
        this.connection = connection;
    }

    public List<WorkerModel> getWorkers() {
        List<WorkerModel> workers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(GET_ALL_WORKERS_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                workers.add(new WorkerModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("surname"),
                        rs.getString("position"),
                        rs.getInt("department_id")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Failed to fetch workers: " + e.getMessage());
        }

        return workers;
    }

    public List<WorkerModel> getWorkersByDepartmentId(int departmentId) {
        List<WorkerModel> workers = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(GET_WORKERS_BY_DEPARTMENT_SQL)) {

            ps.setInt(1, departmentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    workers.add(new WorkerModel(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("position"),
                            rs.getInt("department_id")
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to fetch workers by department: " + e.getMessage());
        }

        return workers;
    }

    public boolean removeWorker(int id) {
        try (PreparedStatement ps = connection.prepareStatement(REMOVE_WORKER_SQL)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Failed to remove worker: " + e.getMessage());
            return false;
        }
    }
}
