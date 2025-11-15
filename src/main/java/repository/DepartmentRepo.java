package repository;

import models.DepartmentModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentRepo {

    private final Connection connection;
    private static final String GET_ALL_DEPARTMENTS_SQL = "SELECT id, name, phone FROM department";

    public DepartmentRepo(Connection connection) {
        this.connection = connection;
    }

    public List<DepartmentModel> getDepartments() {
        List<DepartmentModel> departments = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(GET_ALL_DEPARTMENTS_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                departments.add(new DepartmentModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Failed to fetch departments: " + e.getMessage());
        }

        return departments;
    }
}
