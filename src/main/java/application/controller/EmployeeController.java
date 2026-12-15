
package application.controller;

import application.models.Employee;
import application.models.EmployeeStore;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EmployeeController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;

    @FXML private ChoiceBox<String> positionChoice;
    @FXML private Spinner<Double> salarySpinner;

    @FXML private RadioButton morningRadio;
    @FXML private RadioButton eveningRadio;
    @FXML private ToggleGroup shiftGroup;

    @FXML private TableView<Employee> employeeTable;

    @FXML private TableColumn<Employee, Integer> idColumn;
    @FXML private TableColumn<Employee, String> nameColumn;
    @FXML private TableColumn<Employee, String> phoneColumn;
    @FXML private TableColumn<Employee, String> emailColumn;
    @FXML private TableColumn<Employee, String> positionColumn;
    @FXML private TableColumn<Employee, Double> salaryColumn;
    @FXML private TableColumn<Employee, String> shiftColumn;

    private Employee selectedEmployee;

    @FXML
    public void initialize() {

    	idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
    	nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
    	phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
    	emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
    	positionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
    	salaryColumn.setCellValueFactory(new PropertyValueFactory<>("salary"));
    	shiftColumn.setCellValueFactory(new PropertyValueFactory<>("shift"));
        // Display the employees stored in EmployeeStore
        employeeTable.setItems(EmployeeStore.getEmployees());

        // Available employee positions
        positionChoice.getItems().addAll(
                "Manager",
                "Cashier",
                "Stock Clerk",
                "Security",
                "Accountant"
        );

        positionChoice.setValue("Cashier");

        // Salary spinner configuration
        salarySpinner.setValueFactory(
                new SpinnerValueFactory.DoubleSpinnerValueFactory(
                        0.0, 100000.0, 800.0, 50.0
                )
        );

        // When a table row is selected, show its information
        employeeTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldEmployee, newEmployee) -> {

                    selectedEmployee = newEmployee;

                    if (newEmployee != null) {
                        displayEmployee(newEmployee);
                    }
                });
    }

    // ADD
    @FXML
    public void addEmployee() {

        System.out.println("Add button clicked!");

        if (!validateFields()) {
            return;
        }

        int id = Integer.parseInt(idField.getText().trim());

        if (EmployeeStore.findEmployeeById(id) != null) {
            showMessage("Error", "This ID already exists.");
            return;
        }

        Employee employee = new Employee(
            id,
            nameField.getText().trim(),
            phoneField.getText().trim(),
            emailField.getText().trim(),
            positionChoice.getValue(),
            salarySpinner.getValue(),
            getSelectedShift()
        );

        EmployeeStore.addEmployee(employee);

        System.out.println("Employee added: " + employee.getName());

        clearFields();
    }

    // UPDATE
    @FXML
    public void updateEmployee() {

        if (selectedEmployee == null) {
            showMessage("Error", "Select an employee from the table.");
            return;
        }

        if (!validateFields()) {
            return;
        }

        int newId = Integer.parseInt(idField.getText().trim());

        Employee existing = EmployeeStore.findEmployeeById(newId);

        if (existing != null && existing != selectedEmployee) {
            showMessage("Error", "This employee ID already exists.");
            return;
        }

        selectedEmployee.setId(newId);
        selectedEmployee.setName(nameField.getText().trim());
        selectedEmployee.setPhone(phoneField.getText().trim());
        selectedEmployee.setEmail(emailField.getText().trim());
        selectedEmployee.setPosition(positionChoice.getValue());
        selectedEmployee.setSalary(salarySpinner.getValue());
        selectedEmployee.setShift(getSelectedShift());

        employeeTable.refresh();

        clearFields();
    }

    // DELETE
    @FXML
    public void deleteEmployee() {

        if (selectedEmployee == null) {
            showMessage("Error", "Select an employee from the table.");
            return;
        }

        EmployeeStore.deleteEmployee(selectedEmployee);

        clearFields();
    }

    // CLEAR
    @FXML
    public void clearFields() {

        idField.clear();
        nameField.clear();
        phoneField.clear();
        emailField.clear();

        positionChoice.setValue("Cashier");
        salarySpinner.getValueFactory().setValue(800.0);

        shiftGroup.selectToggle(null);

        selectedEmployee = null;
        employeeTable.getSelectionModel().clearSelection();
    }

    // Display selected employee in the input controls
    private void displayEmployee(Employee employee) {

        idField.setText(String.valueOf(employee.getId()));
        nameField.setText(employee.getName());
        phoneField.setText(employee.getPhone());
        emailField.setText(employee.getEmail());

        positionChoice.setValue(employee.getPosition());
        salarySpinner.getValueFactory().setValue(employee.getSalary());

        if ("Morning".equals(employee.getShift())) {
            morningRadio.setSelected(true);
        } else if ("Evening".equals(employee.getShift())) {
            eveningRadio.setSelected(true);
        } else {
            shiftGroup.selectToggle(null);
        }
    }

    // Get the selected shift
    private String getSelectedShift() {

        if (morningRadio.isSelected()) {
            return "Morning";
        }

        if (eveningRadio.isSelected()) {
            return "Evening";
        }

        return "";
    }

    // Validate user input
    private boolean validateFields() {

        if (idField.getText().trim().isEmpty()
                || nameField.getText().trim().isEmpty()
                || phoneField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()
                || positionChoice.getValue() == null
                || shiftGroup.getSelectedToggle() == null) {

            showMessage("Error", "Please fill in all fields.");
            return false;
        }
        
     // Name cannot contain numbers
        if (nameField.getText().matches(".*\\d.*")) {
            showMessage("Invalid Name", "Name cannot contain numbers.");
            return false;
        }
        if (!emailField.getText().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showMessage("Invalid Email", "Please enter a valid email address.");
            return false;
        }

        // Phone number must contain at least 8 digits
        if (!phoneField.getText().matches("\\d{8}")) {
            showMessage("Invalid Phone", "Phone number must contain at least 8 digits.");
            return false;
        }

        try {
            int id = Integer.parseInt(idField.getText().trim());

            if (id <= 0) {
                showMessage("Error", "ID must be a positive number.");
                return false;
            }

        } catch (NumberFormatException e) {
            showMessage("Error", "ID must be a valid integer.");
            return false;
        }

        // Commit text entered directly into the editable spinner
        try {
            salarySpinner.commitValue();
        } catch (Exception e) {
            showMessage("Error", "Enter a valid salary.");
            return false;
        }

        if (salarySpinner.getValue() < 0) {
            showMessage("Error", "Salary cannot be negative.");
            return false;
        }

        return true;
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
