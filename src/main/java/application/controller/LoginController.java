package application.controller;

import java.io.IOException;
import java.sql.SQLException;

import application.models.AccountsStore;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML
    private TextField Username;

    @FXML
    private PasswordField Password;

    @FXML
    private Button LogButton;

    @FXML
    private Label errorMsg;

    @FXML
    private void SwitchToHome(ActionEvent action) throws IOException {
        String username = Username.getText().trim();
        String password = Password.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorMsg.setText("Username and password are required!");
            return;
        }

        boolean valid;
        try {
            // the password is hashed and compared with the hash stored in the accounts table
            valid = AccountsStore.authenticate(username, password);
        } catch (SQLException e) {
            errorMsg.setText("Database error: could not check the login.");
            e.printStackTrace();
            return;
        }

        if (valid) {
            // Correct login: show the Employee page in this same window
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/resources/Employee.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 920, 672);
            Stage stage = (Stage) LogButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Employee Page");
            stage.sizeToScene();
        } else {
            errorMsg.setText("Incorrect username and/or password");
        }
    }
}