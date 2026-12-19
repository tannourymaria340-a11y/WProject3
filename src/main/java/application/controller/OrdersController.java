package application.controller;

import java.sql.SQLException;
import java.time.LocalDate;

import application.models.Client;
import application.models.ClientsStore;
import application.models.Order;
import application.models.OrdersStore;
import application.models.Product;
import application.models.ProductsStore;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

// CONTROLLER: connects Orders.fxml with Order and OrdersStore
public class OrdersController {

    @FXML private TextField idField;
    @FXML private ComboBox<Client> clientBox;
    @FXML private ComboBox<Product> productBox;
    @FXML private Spinner<Integer> quantitySpinner;
    @FXML private DatePicker datePicker;
    @FXML private ChoiceBox<String> statusChoice;

    @FXML private TableView<Order> orderTable;

    @FXML private TableColumn<Order, Integer> idColumn;
    @FXML private TableColumn<Order, String> clientColumn;
    @FXML private TableColumn<Order, String> productColumn;
    @FXML private TableColumn<Order, Integer> quantityColumn;
    @FXML private TableColumn<Order, Double> totalColumn;
    @FXML private TableColumn<Order, String> dateColumn;
    @FXML private TableColumn<Order, String> statusColumn;

    private Order selectedOrder;

    @FXML
    public void initialize() {

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        productColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Show "id - name" in the Client and Product drop-downs
        clientBox.setConverter(new StringConverter<Client>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getId() + " - " + c.getName(); }
            @Override public Client fromString(String s) { return null; }
        });
        productBox.setConverter(new StringConverter<Product>() {
            @Override public String toString(Product p) { return p == null ? "" : p.getId() + " - " + p.getName(); }
            @Override public Product fromString(String s) { return null; }
        });

        try {
            // copies, so this page does not change the lists of the Clients and Products pages
            clientBox.setItems(FXCollections.observableArrayList(ClientsStore.getClients()));
            productBox.setItems(FXCollections.observableArrayList(ProductsStore.getProducts()));
            orderTable.setItems(OrdersStore.getOrders());
        } catch (SQLException e) {
            showMessage("Database Error", "Could not load orders: " + e.getMessage());
        }

        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 1));

        statusChoice.getItems().addAll("Pending", "Shipped", "Delivered", "Cancelled");
        statusChoice.setValue("Pending");

        datePicker.setValue(LocalDate.now());

        // When a row is clicked, show its information in the fields
        orderTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldOrder, newOrder) -> {
                    selectedOrder = newOrder;
                    if (newOrder != null) {
                        displayOrder(newOrder);
                    }
                });
    }

    // ADD
    @FXML
    public void addOrder() {

        if (!validateFields()) {
            return;
        }

        int id = Integer.parseInt(idField.getText().trim());

        try {
            if (OrdersStore.findOrderById(id) != null) {
                showMessage("Error", "This ID already exists.");
                return;
            }
            OrdersStore.addOrder(buildOrder(id));
        } catch (SQLException e) {
            showMessage("Database Error", "Could not add order: " + e.getMessage());
            return;
        }

        clearFields();
    }

    // UPDATE
    @FXML
    public void updateOrder() {

        if (selectedOrder == null) {
            showMessage("Error", "Select an order from the table.");
            return;
        }

        if (!validateFields()) {
            return;
        }

        int newId = Integer.parseInt(idField.getText().trim());
        int oldId = selectedOrder.getId();

        try {
            // the id was changed to one that another order already uses
            if (newId != oldId && OrdersStore.findOrderById(newId) != null) {
                showMessage("Error", "This order ID already exists.");
                return;
            }
            OrdersStore.updateOrder(oldId, buildOrder(newId));
        } catch (SQLException e) {
            showMessage("Database Error", "Could not update order: " + e.getMessage());
            return;
        }

        clearFields();
    }

    // DELETE
    @FXML
    public void deleteOrder() {

        if (selectedOrder == null) {
            showMessage("Error", "Select an order from the table.");
            return;
        }

        try {
            OrdersStore.deleteOrder(selectedOrder);
        } catch (SQLException e) {
            showMessage("Database Error", "Could not delete order: " + e.getMessage());
            return;
        }

        clearFields();
    }

    // CLEAR
    @FXML
    public void clearFields() {
        idField.clear();
        clientBox.setValue(null);
        productBox.setValue(null);
        quantitySpinner.getValueFactory().setValue(1);
        datePicker.setValue(LocalDate.now());
        statusChoice.setValue("Pending");

        selectedOrder = null;
        orderTable.getSelectionModel().clearSelection();
    }

    // Makes an Order from what is typed in the fields
    private Order buildOrder(int id) {
        Client client = clientBox.getValue();
        Product product = productBox.getValue();
        int quantity = quantitySpinner.getValue();

        return new Order(
                id,
                client.getId(), client.getName(),
                product.getId(), product.getName(),
                quantity,
                quantity * product.getPrice(),
                datePicker.getValue().toString(),
                statusChoice.getValue());
    }

    // Put the selected order's data in the fields
    private void displayOrder(Order order) {
        idField.setText(String.valueOf(order.getId()));

        for (Client c : clientBox.getItems()) {
            if (c.getId() == order.getClientId()) {
                clientBox.setValue(c);
            }
        }
        for (Product p : productBox.getItems()) {
            if (p.getId() == order.getProductId()) {
                productBox.setValue(p);
            }
        }

        quantitySpinner.getValueFactory().setValue(order.getQuantity());
        datePicker.setValue(LocalDate.parse(order.getOrderDate()));
        statusChoice.setValue(order.getStatus());
    }

    // Check what the user typed
    private boolean validateFields() {

        if (idField.getText().trim().isEmpty()
                || clientBox.getValue() == null
                || productBox.getValue() == null
                || datePicker.getValue() == null
                || statusChoice.getValue() == null) {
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

        // Commit a number typed directly into the spinner
        try {
            quantitySpinner.commitValue();
        } catch (Exception e) {
            showMessage("Error", "Enter a valid quantity.");
            return false;
        }

        if (datePicker.getValue().isAfter(LocalDate.now())) {
            showMessage("Error", "The order date cannot be in the future.");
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
