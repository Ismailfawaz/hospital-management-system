package com.hospital.controller;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class DoctorManagementController {
    @FXML
    private TextField firstNameField;
    
    @FXML
    private TextField lastNameField;
    
    @FXML
    private TextField specializationField;
    
    @FXML
    private TextField phoneField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private TextField scheduleField;
    
    @FXML
    private TableView<Doctor> doctorTable;
    
    @FXML
    private TableColumn<Doctor, Integer> idColumn;
    
    @FXML
    private TableColumn<Doctor, String> firstNameColumn;
    
    @FXML
    private TableColumn<Doctor, String> lastNameColumn;
    
    @FXML
    private TableColumn<Doctor, String> specializationColumn;
    
    @FXML
    private TableColumn<Doctor, String> phoneColumn;
    
    @FXML
    private TableColumn<Doctor, String> emailColumn;
    
    private DoctorDAO doctorDAO;
    private Doctor selectedDoctor;
    
    @FXML
    public void initialize() {
        doctorDAO = new DoctorDAO();
        setupTable();
        loadDoctors();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        specializationColumn.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        // Enable row selection
        doctorTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedDoctor = newSelection;
                populateFields(selectedDoctor);
            }
        });
    }
    
    private void loadDoctors() {
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        ObservableList<Doctor> doctorList = FXCollections.observableArrayList(doctors);
        doctorTable.setItems(doctorList);
    }
    
    @FXML
    private void handleAdd() {
        if (validateFields()) {
            Doctor doctor = new Doctor();
            doctor.setFirstName(firstNameField.getText().trim());
            doctor.setLastName(lastNameField.getText().trim());
            doctor.setSpecialization(specializationField.getText().trim());
            doctor.setPhone(phoneField.getText().trim());
            doctor.setEmail(emailField.getText().trim());
            doctor.setSchedule(scheduleField.getText().trim());
            
            if (doctorDAO.createDoctor(doctor)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor added successfully!");
                clearFields();
                loadDoctors();
            } else {
                String err = doctorDAO.getLastError();
                String msg = "Failed to add doctor." + (err != null ? "\n" + err : "");
                showAlert(Alert.AlertType.ERROR, "Error", msg);
            }
        }
    }
    
    @FXML
    private void handleUpdate() {
        if (selectedDoctor == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a doctor to update.");
            return;
        }
        
        if (validateFields()) {
            selectedDoctor.setFirstName(firstNameField.getText().trim());
            selectedDoctor.setLastName(lastNameField.getText().trim());
            selectedDoctor.setSpecialization(specializationField.getText().trim());
            selectedDoctor.setPhone(phoneField.getText().trim());
            selectedDoctor.setEmail(emailField.getText().trim());
            selectedDoctor.setSchedule(scheduleField.getText().trim());
            
            if (doctorDAO.updateDoctor(selectedDoctor)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor updated successfully!");
                clearFields();
                loadDoctors();
                selectedDoctor = null;
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update doctor.");
            }
        }
    }
    
    @FXML
    private void handleDelete() {
        if (selectedDoctor == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a doctor to delete.");
            return;
        }
        
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Doctor");
        confirmation.setContentText("Are you sure you want to delete " + selectedDoctor.getFullName() + "?");
        
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            if (doctorDAO.deleteDoctor(selectedDoctor.getId())) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Doctor deleted successfully!");
                clearFields();
                loadDoctors();
                selectedDoctor = null;
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete doctor.");
            }
        }
    }
    
    @FXML
    private void handleClear() {
        clearFields();
        doctorTable.getSelectionModel().clearSelection();
        selectedDoctor = null;
    }
    
    private void populateFields(Doctor doctor) {
        firstNameField.setText(doctor.getFirstName());
        lastNameField.setText(doctor.getLastName());
        specializationField.setText(doctor.getSpecialization());
        phoneField.setText(doctor.getPhone());
        emailField.setText(doctor.getEmail());
        scheduleField.setText(doctor.getSchedule());
    }
    
    private boolean validateFields() {
        if (firstNameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter first name.");
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter last name.");
            return false;
        }
        if (specializationField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter specialization.");
            return false;
        }
        return true;
    }
    
    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
        specializationField.clear();
        phoneField.clear();
        emailField.clear();
        scheduleField.clear();
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

