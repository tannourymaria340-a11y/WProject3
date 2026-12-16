package application.controller;

import java.io.IOException;
import java.net.URL;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class HomeController {

    @FXML private Button EmployeeButton;
    @FXML private Button ProductsButton;
    @FXML private Button ClientsButton;
    @FXML private Button OrdersButton;
    @FXML private Button LogoutButton;
    @FXML private HBox root;
    @FXML private ImageView homeImage;

    private Stage managementStage;

    /** Makes the Home window resizable and the picture follow the window size. */
    @FXML
    private void initialize() {
        homeImage.fitWidthProperty().bind(root.widthProperty().multiply(0.5));
        homeImage.fitHeightProperty().bind(root.heightProperty());
        root.sceneProperty().addListener((o, oldScene, scene) -> {
            if (scene != null) {
                scene.windowProperty().addListener((o2, oldWin, win) -> {
                    if (win instanceof Stage) ((Stage) win).setResizable(true);
                });
            }
        });
    }

    private static final double PAGE_WIDTH  = 920;
    private static final double PAGE_HEIGHT = 672;
    private static final double PAGE_X = 600;
    private static final double PAGE_Y = 10;

    // pages

    @FXML
    private void openEmployee(ActionEvent event) throws IOException {
        
        openManagementPage("/resources/Login.fxml", "Employee Login", false);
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

    /** Closes the open management window (logs out of it) and stays on Home. */
    @FXML
    private void logout(ActionEvent event) {
        if (managementStage != null && managementStage.isShowing()) {
            managementStage.close();
        }
    }

    // ---------------------------------------------------------------- helpers

    private void openManagementPage(String fxmlPath, String title) throws IOException {
        openManagementPage(fxmlPath, title, true);
    }

    private void openManagementPage(String fxmlPath, String title, boolean fixedSize) throws IOException {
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
        Scene scene = fixedSize
                ? new Scene(loader.load(), PAGE_WIDTH, PAGE_HEIGHT)
                : new Scene(loader.load());   // the login page keeps its own size

        if (managementStage != null && managementStage.isShowing()) {
            // A page is already open: switch the scene, no new stage
            managementStage.setScene(scene);
            managementStage.setTitle(title);
            managementStage.sizeToScene();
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