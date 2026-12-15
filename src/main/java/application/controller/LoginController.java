package application.controller;
import java.io.IOException;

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
        String username = Username.getText();
        String password = Password.getText();
        if(username.equals("Maria") && password.equals("Maria123")
        || username.equals("Christa") && password.equals("Christa345")
         || username.equals("Elie" ) && password.equals("Elie567") 
         || username.equals("Jason") && password.equals("Jason899")
        		) {
        	FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/resources/Home.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) LogButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Home Page");
            
        }else if(username.equals("") || password.equals("")) {
            errorMsg.setText("Username and password are required!");
        }
        else {
            errorMsg.setText("Incorrect username and/or password");
        }
        
            
       

        }
    }


