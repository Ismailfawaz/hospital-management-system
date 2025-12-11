package com.hospital.controller;

import com.hospital.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.io.PrintWriter;
import java.io.StringWriter;

public class MainController {
    @FXML
    private BorderPane mainPane;
    
    @FXML
    private Button patientRegistrationBtn;
    
    @FXML
    private Button appointmentSchedulerBtn;
    
    @FXML
    private Button doctorManagementBtn;
    
    @FXML
    private Button logoutBtn;
    
    private User loggedInUser;
    
    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
    }
    
    @FXML
    private void initialize() {
        // Actions are defined in FXML
    }
    
    @FXML
    private void handleRegisterPatient() {
        loadView("/com/hospital/view/PatientRegistrationView.fxml");
    }

    @FXML
    private void handleViewPatients() {
        System.out.println("MainController: handleViewPatients() called");
        loadView("/com/hospital/view/PatientsView.fxml");
    }

    @FXML
    private void handleViewAppointments() {
        System.out.println("MainController: handleViewAppointments() called");
        loadView("/com/hospital/view/AppointmentsView.fxml");
    }

    @FXML
    private void handleViewDoctors() {
        System.out.println("MainController: handleViewDoctors() called");
        loadView("/com/hospital/view/DoctorsView.fxml");
    }
    
    @FXML
    private void handleAppointmentScheduler() {
        loadView("/com/hospital/view/AppointmentView.fxml");
    }
    
    @FXML
    private void handleDoctorManagement() {
        loadView("/com/hospital/view/DoctorManagementView.fxml");
    }
    
    private void loadView(String fxmlPath) {
        try {
            String resourcePath = fxmlPath.startsWith("/") ? fxmlPath.substring(1) : fxmlPath;
            java.net.URL resource = getClass().getClassLoader().getResource(resourcePath);
            if (resource == null) {
                // Try alternate lookup strategies (some environments package resources differently)
                System.err.println("Resource not found via ClassLoader: " + resourcePath + ", trying fallbacks...");
                resource = getClass().getResource(resourcePath);
                if (resource == null) resource = getClass().getResource("/" + resourcePath);
                if (resource == null) resource = getClass().getClassLoader().getResource("/" + resourcePath);
                if (resource == null) {
                    System.err.println("ERROR: Resource not found after fallbacks: " + resourcePath);
                    // Try loading directly from the filesystem (helpful during development when FXML isn't on classpath)
                    try {
                        java.io.File f = new java.io.File(System.getProperty("user.dir"), resourcePath);
                        if (!f.exists()) {
                            // also try src path
                            f = new java.io.File(System.getProperty("user.dir"), "src/main/java/" + resourcePath);
                        }
                        if (f.exists()) {
                            System.out.println("Loading FXML directly from file system: " + f.getAbsolutePath());
                            FXMLLoader loader = new FXMLLoader(f.toURI().toURL());
                            Parent root = loader.load();
                            mainPane.setCenter(root);
                            return;
                        }
                    } catch (Exception ex) {
                        System.err.println("Filesystem fallback failed: " + ex.getMessage());
                    }

                    // Show an alert to the user so it's obvious in the UI
                    final String rp = resourcePath;
                    javafx.application.Platform.runLater(() -> {
                        Alert a = new Alert(Alert.AlertType.ERROR);
                        a.setTitle("View Load Error");
                        a.setHeaderText("Resource not found: " + rp);
                        a.setContentText("Could not find FXML resource: " + rp + " on the classpath or filesystem.\nPlease ensure the FXML file exists in the build output.");
                        a.showAndWait();
                    });
                    return;
                }
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();
            mainPane.setCenter(root);
        } catch (Exception e) {
            System.err.println("Exception loading view: " + fxmlPath);
            e.printStackTrace();
            try {
                // write stacktrace to a log file to make it easy to paste here
                String logName = "view-load-error.log";
                java.io.File logFile = new java.io.File(System.getProperty("user.dir"), logName);
                try (java.io.FileWriter fw = new java.io.FileWriter(logFile, true); java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                    pw.println("--- View load failure: " + fxmlPath + " ---");
                    e.printStackTrace(pw);
                    pw.println();
                } catch (Exception ioex) {
                    System.err.println("Failed to write view load log: " + ioex.getMessage());
                }

                final String logPath = logFile.getAbsolutePath();
                javafx.application.Platform.runLater(() -> {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("View Load Error");
                    a.setHeaderText("Failed to load view: " + fxmlPath);
                    a.setContentText("An error occurred while loading the view. Details were written to: " + logPath + "\n\nOpen the log and paste the contents when reporting this error.");
                    a.getDialogPane().setExpandableContent(new TextArea("See log: " + logPath));
                    a.showAndWait();

                    // show a simple placeholder in the mainPane so the user sees something
                    javafx.scene.layout.VBox box = new javafx.scene.layout.VBox();
                    box.setStyle("-fx-padding: 20;");
                    javafx.scene.control.Label lbl = new javafx.scene.control.Label("Failed to load view: " + fxmlPath + "\nSee log: " + logPath);
                    lbl.setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold;");
                    box.getChildren().add(lbl);
                    mainPane.setCenter(box);
                });
            } catch (Exception ex) {
                // fallback: print both exceptions
                System.err.println("Secondary error while reporting view load failure: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
    
    @FXML
    private void handleLogout() {
        try {
            Parent root = FXMLLoader.load(getClass().getClassLoader().getResource("com/hospital/view/LoginView.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.setTitle("Hospital Management System - Login");
            stage.setScene(scene);
            stage.setMaximized(false);
            stage.setResizable(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
