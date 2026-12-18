package application.controller;

import java.sql.SQLException;

import application.models.Client;
import application.models.ClientsStore;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

// CONTROLLER: connects Clients.fxml with Client and ClientsStore
public class ClientsController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private ChoiceBox<String> typeChoice;

    @FXML private TableView<Client> clientTable;

    @FXML private TableColumn<Client, Integer> idColumn;
    @FXML private TableColumn<Client, String> nameColumn;
    @FXML private TableColumn<Client, String> phoneColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> addressColumn;
    @FXML private TableColumn<Client, String> typeColumn;

    private Client selectedClient;

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        // Show the clients loaded from MySQL by ClientsStore
        try {
            clientTable.setItems(ClientsStore.getClients());
        } catch (SQLException e) {
            showMessage("Database Error", "Could not load clients: " + e.getMessage());
        }

        typeChoice.getItems().addAll("Regular", "VIP");
        typeChoice.setValue("Regular");

        // When a row is clicked, show its information in the fields
        clientTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldClient, newClient) -> {
                    selectedClient = newClient;
                    if (newClient != null) {
                        displayClient(newClient);
                    }
                });
    }

    // ADD
    @FXML
    public void addClient() {

        if (!validateFields()) {
            return;
        }

        int id = Integer.parseInt(idField.getText().trim());

        try {
            if (ClientsStore.findClientById(id) != null) {
                showMessage("Error", "This ID already exists.");
                return;
            }

            Client client = new Client(
                    id,
                    nameField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim(),
                    typeChoice.getValue());

            ClientsStore.addClient(client);
        } catch (SQLException e) {
            showMessage("Database Error", "Could not add client: " + e.getMessage());
            return;
        }

        clearFields();
    }

    // UPDATE
    @FXML
    public void updateClient() {

        if (selectedClient == null) {
            showMessage("Error", "Select a client from the table.");
            return;
        }

        if (!validateFields()) {
            return;
        }

        int newId = Integer.parseInt(idField.getText().trim());
        int oldId = selectedClient.getId();

        try {
            // the id was changed to one that another client already uses
            if (newId != oldId && ClientsStore.findClientById(newId) != null) {
                showMessage("Error", "This client ID already exists.");
                return;
            }

            selectedClient.setId(newId);
            selectedClient.setName(nameField.getText().trim());
            selectedClient.setPhone(phoneField.getText().trim());
            selectedClient.setEmail(emailField.getText().trim());
            selectedClient.setAddress(addressField.getText().trim());
            selectedClient.setType(typeChoice.getValue());

            ClientsStore.updateClient(oldId, selectedClient);
        } catch (SQLException e) {
            showMessage("Database Error", "Could not update client: " + e.getMessage());
            return;
        }

        clientTable.refresh();
        clearFields();
    }

    // DELETE
    @FXML
    public void deleteClient() {

        if (selectedClient == null) {
            showMessage("Error", "Select a client from the table.");
            return;
        }

        try {
            ClientsStore.deleteClient(selectedClient);
        } catch (SQLException e) {
            showMessage("Database Error", "Could not delete client: " + e.getMessage());
            return;
        }

        clearFields();
    }

    // CLEAR
    @FXML
    public void clearFields() {
        idField.clear();
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();
        typeChoice.setValue("Regular");

        selectedClient = null;
        clientTable.getSelectionModel().clearSelection();
    }

    // Put the selected client's data in the fields
    private void displayClient(Client client) {
        idField.setText(String.valueOf(client.getId()));
        nameField.setText(client.getName());
        phoneField.setText(client.getPhone());
        emailField.setText(client.getEmail());
        addressField.setText(client.getAddress());
        typeChoice.setValue(client.getType());
    }

    // Check what the user typed
    private boolean validateFields() {

        if (idField.getText().trim().isEmpty()
                || nameField.getText().trim().isEmpty()
                || phoneField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()
                || addressField.getText().trim().isEmpty()
                || typeChoice.getValue() == null) {
            showMessage("Error", "Please fill in all fields.");
            return false;
        }

        try {
            if (Integer.parseInt(idField.getText().trim()) <= 0) {
                showMessage("Error", "ID must be a positive number.");
                return false;
            }
        } catch (NumberFormatException e) {
            showMessage("Error", "ID must be a valid number.");
            return false;
        }

        if (nameField.getText().matches(".*\\d.*")) {
            showMessage("Invalid Name", "Name cannot contain numbers.");
            return false;
        }

        if (!phoneField.getText().trim().matches("\\d{8}")) {
            showMessage("Invalid Phone", "Phone number must contain exactly 8 digits.");
            return false;
        }

        if (!emailField.getText().trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showMessage("Invalid Email", "Please enter a valid email address.");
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
