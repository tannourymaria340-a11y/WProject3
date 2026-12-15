
package application.models;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class EmployeeStore {

    private static final ObservableList<Employee> employees =
            FXCollections.observableArrayList();

    public static ObservableList<Employee> getEmployees() {
        return employees;
    }
    
    static {
        employees.addAll(
            new Employee(1, "John Smith", "03123456", "john@gmail.com",
                         "Manager", 1500.0, "Morning"),

            new Employee(2, "Sarah Davis", "70123456", "sarah@gmail.com",
                         "Cashier", 800.0, "Evening"),

            new Employee(3, "Michael Brown", "71123456", "michael@gmail.com",
                         "Stock Keeper", 900.0, "Morning"),

            new Employee(4, "Emma Wilson", "76123456", "emma@gmail.com",
                         "Cashier", 800.0, "Morning"),

            new Employee(5, "David Miller", "79123456", "david@gmail.com",
                         "Security", 1000.0, "Evening"),

            new Employee(6, "Lisa Taylor", "81123456", "lisa@gmail.com",
                         "Stock Keeper", 900.0, "Evening")
        );
    }

    public static void addEmployee(Employee employee) {
        employees.add(employee);
    }

    public static void deleteEmployee(Employee employee) {
        employees.remove(employee);
    }

    public static Employee findEmployeeById(int id) {
        for (Employee employee : employees) {
            if (employee.getId() == id) {
                return employee;
            }
        }

        return null;
    }
}
