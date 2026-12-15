package application.controller;
import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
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
        if(username.equals("jawad") && password.equals("jawad123")
        		// ||username.equals("user2") && password.equals("pass2")  user2 change user and pass to your favor
        		// ||username.equals("user3") && password.equals("pass2")  user3 change user and pass to your favor
        		// ||username.equals("user4") && password.equals("pass2")  user4 change user and pass to your favor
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


