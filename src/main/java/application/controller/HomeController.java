package application.controller;

import java.io.IOException;
import java.net.URL;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * Controller of Home.fxml.
 *
 * Each management button opens its page in ONE shared "management" window:
 *  - nothing open  -> a new window is created
 *  - already open  -> the scene of that same window is replaced
 * The Home window always stays open behind it, so a page's "Back to Home"
 * button only needs to close its own window.
 */
public class HomeController {

    @FXML private Button EmployeeButton;
    @FXML private Button ProductsButton;
    @FXML private Button ClientsButton;
    @FXML private Button OrdersButton;
    @FXML private Button LogoutButton;

    private Stage managementStage;

    private static final double PAGE_WIDTH  = 920;
    private static final double PAGE_HEIGHT = 672;
    private static final double PAGE_X = 600;
    private static final double PAGE_Y = 10;

    // ------------------------------------------------------------------ pages

    @FXML
    private void openEmployee(ActionEvent event) throws IOException {
        openManagementPage("/resources/Employee.fxml", "Employee Page");
    }

    @FXML
    private void openProducts(ActionEvent event) throws IOException {
        openManagementPage("/resources/Products.fxml", "Products Page");
    }

    @FXML
    private void openClients(ActionEvent event) throws IOException {
        openManagementPage("/resources/Clients.fxml", "Clients Page");
    }

    @FXML
    private void openOrders(ActionEvent event) throws IOException {
        openManagementPage("/resources/Orders.fxml", "Orders Page");
    }

    // ----------------------------------------------------------------- logout

    /** Closes any open management window and returns to the Login page. */
    @FXML
    private void logout(ActionEvent event) throws IOException {
        if (managementStage != null && managementStage.isShowing()) {
            managementStage.close();
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/Login.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = (Stage) LogoutButton.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("Login Page");
    }

    // ---------------------------------------------------------------- helpers

    private void openManagementPage(String fxmlPath, String title) throws IOException {
        URL location = getClass().getResource(fxmlPath);

        // Page not built yet (for example Products or Orders): tell the user instead of crashing
        if (location == null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(title + " is not available yet.");
            alert.showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(location);
        Scene scene = new Scene(loader.load(), PAGE_WIDTH, PAGE_HEIGHT);

        if (managementStage != null && managementStage.isShowing()) {
            // A page is already open: switch the scene, no new stage
            managementStage.setScene(scene);
            managementStage.setTitle(title);
            managementStage.toFront();
        } else {
            // Nothing is open: create the stage once
            managementStage = new Stage();
            managementStage.setScene(scene);
            managementStage.setTitle(title);
            managementStage.setX(PAGE_X);
            managementStage.setY(PAGE_Y);
            managementStage.show();
        }
    }
}
