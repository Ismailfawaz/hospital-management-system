package com.hospital.controller;

import com.hospital.dao.UserDAO;
import com.hospital.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    private UserDAO userDAO;
    
    @FXML
    public void initialize() {
        userDAO = new UserDAO();
    }
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter both username and password.");
            return;
        }
        
        User user = userDAO.authenticate(username, password);
        
        if (user != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("com/hospital/view/MainView.fxml"));
                Parent root = loader.load();
                
                MainController mainController = loader.getController();
                mainController.setLoggedInUser(user);
                
                Stage stage = (Stage) usernameField.getScene().getWindow();
                Scene scene = new Scene(root);
                stage.setTitle("Hospital Management System");
                stage.setScene(scene);
                stage.setMaximized(true);
            } catch (Exception e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to load main view.");
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
        }
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
