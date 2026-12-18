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

public class HomeController {

    @FXML private Button EmployeeButton;
    @FXML private Button ProductsButton;
    @FXML private Button ClientsButton;
    @FXML private Button OrdersButton;

    // The second window that shows the pages (login, employee, ...)
    private Stage managementStage;

    private static final double PAGE_WIDTH  = 920;
    private static final double PAGE_HEIGHT = 672;
    private static final double PAGE_X = 600;
    private static final double PAGE_Y = 10;

    // ------------------------------------------------------------------ pages

    @FXML
    private void openEmployee(ActionEvent event) throws IOException {
        // Employee Management needs a login first.
        // The login page opens, and after a correct login it shows the Employee page.
        openManagementPage("/resources/Login.fxml", "Employee Login", false);
    }

    @FXML
    private void openProducts(ActionEvent event) throws IOException {
        openManagementPage("/resources/Products.fxml", "Products Page", true);
    }

    @FXML
    private void openClients(ActionEvent event) throws IOException {
        openManagementPage("/resources/Clients.fxml", "Clients Page", true);
    }

    @FXML
    private void openOrders(ActionEvent event) throws IOException {
        openManagementPage("/resources/Orders.fxml", "Orders Page", true);
    }

    // ---------------------------------------------------------------- helpers

    // fixedSize = true  -> the page is shown at 920 x 672
    // fixedSize = false -> the page keeps its own size (used for the small login page)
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
                : new Scene(loader.load());

        if (managementStage != null && managementStage.isShowing()) {
            // A page is already open: switch its content, no new window
            managementStage.setScene(scene);
            managementStage.setTitle(title);
            managementStage.sizeToScene();
            managementStage.toFront();
        } else {
            // Nothing is open: create the window once
            managementStage = new Stage();
            managementStage.setScene(scene);
            managementStage.setTitle(title);
            managementStage.setX(PAGE_X);
            managementStage.setY(PAGE_Y);
            managementStage.show();
        }
    }
}