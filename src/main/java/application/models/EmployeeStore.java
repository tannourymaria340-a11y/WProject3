package application.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import application.db.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * All employee data access (JDBC / SQL) lives in this class only.
 * The controller never touches the database directly.
 *
 * The ObservableList is a copy of the table kept in memory so the TableView
 * updates by itself. Every change is first written to MySQL, then to the list.
 */
public class EmployeeStore {

    private static final ObservableList<Employee> employees =
            FXCollections.observableArrayList();

    /** SELECT: reloads all employees from MySQL and returns the list. */
    public static ObservableList<Employee> getEmployees() throws SQLException {
        String sql = "SELECT id, name, phone, email, position, salary, shift FROM employees ORDER BY id";

        employees.clear();

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                employees.add(new Employee(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("position"),
                        rs.getDouble("salary"),
                        rs.getString("shift")));
            }
        }
        return employees;
    }

    /** INSERT */
    public static void addEmployee(Employee e) throws SQLException {
        String sql = "INSERT INTO employees (id, name, phone, email, position, salary, shift) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getPhone());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getPosition());
            ps.setDouble(6, e.getSalary());
            ps.setString(7, e.getShift());
            ps.executeUpdate();
        }
        employees.add(e);
    }

    /** UPDATE: oldId is the id the employee had BEFORE editing (the id itself may change). */
    public static void updateEmployee(int oldId, Employee e) throws SQLException {
        String sql = "UPDATE employees SET id = ?, name = ?, phone = ?, email = ?, "
                   + "position = ?, salary = ?, shift = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getPhone());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getPosition());
            ps.setDouble(6, e.getSalary());
            ps.setString(7, e.getShift());
            ps.setInt(8, oldId);
            ps.executeUpdate();
        }
    }

    /** DELETE */
    public static void deleteEmployee(Employee e) throws SQLException {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, e.getId());
            ps.executeUpdate();
        }
        employees.remove(e);
    }

    /** SELECT one: returns the employee with this id, or null. */
    public static Employee findEmployeeById(int id) throws SQLException {
        String sql = "SELECT id, name, phone, email, position, salary, shift FROM employees WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Employee(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("position"),
                            rs.getDouble("salary"),
                            rs.getString("shift"));
                }
            }
        }
        return null;
    }
}