package com.hospital.controller;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableRow;


public class PatientRegistrationController {
    @FXML
    private TextField firstNameField;
    
    @FXML
    private TextField lastNameField;
    
    @FXML
    private DatePicker dateOfBirthPicker;
    
    @FXML
    private RadioButton maleRadio;
    
    @FXML
    private RadioButton femaleRadio;
    
    @FXML
    private TextField phoneField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private TextField addressField;
    
    private PatientDAO patientDAO;
    private ToggleGroup genderGroup;
    @FXML
    private TableView<Patient> patientTable;

    @FXML
    private TableColumn<Patient, Integer> idColumn;

    @FXML
    private TableColumn<Patient, String> firstNameColumn;

    @FXML
    private TableColumn<Patient, String> lastNameColumn;

    @FXML
    private TableColumn<Patient, String> dobColumn;

    @FXML
    private TableColumn<Patient, String> genderColumn;

    @FXML
    private TableColumn<Patient, String> phoneColumn;

    @FXML
    private TableColumn<Patient, String> emailColumn;
    
    @FXML
    public void initialize() {
        patientDAO = new PatientDAO();
        genderGroup = new ToggleGroup();
        maleRadio.setToggleGroup(genderGroup);
        femaleRadio.setToggleGroup(genderGroup);
        setupTable();
        loadPatients();
    }

    private void setupTable() {
        if (idColumn != null) idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (firstNameColumn != null) firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        if (lastNameColumn != null) lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        if (dobColumn != null) dobColumn.setCellValueFactory(cellData -> {
            return new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDateOfBirth() != null ? cellData.getValue().getDateOfBirth().toString() : "");
        });
        if (genderColumn != null) genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        if (phoneColumn != null) phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        if (emailColumn != null) emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        if (patientTable != null) {
            patientTable.setRowFactory(tv -> {
                TableRow<Patient> row = new TableRow<>();
                row.setOnMouseClicked(e -> {
                    if (!row.isEmpty() && e.getClickCount() == 2) {
                        Patient p = row.getItem();
                        populateFields(p);
                    }
                });
                return row;
            });
        }
    }

    private void loadPatients() {
        if (patientTable == null) return;
        ObservableList<Patient> list = FXCollections.observableArrayList(patientDAO.getAllPatients());
        patientTable.setItems(list);
    }

    private void populateFields(Patient patient) {
        if (patient == null) return;
        firstNameField.setText(patient.getFirstName());
        lastNameField.setText(patient.getLastName());
        if (patient.getDateOfBirth() != null) dateOfBirthPicker.setValue(patient.getDateOfBirth());
        if (patient.getGender() != null) {
            if (patient.getGender().equalsIgnoreCase("Male")) genderGroup.selectToggle(maleRadio);
            else if (patient.getGender().equalsIgnoreCase("Female")) genderGroup.selectToggle(femaleRadio);
            else genderGroup.selectToggle(null);
        }
        phoneField.setText(patient.getPhone());
        emailField.setText(patient.getEmail());
        addressField.setText(patient.getAddress());
    }
    
    @FXML
    private void handleRegister() {
        if (validateFields()) {
            Patient patient = new Patient();
            patient.setFirstName(firstNameField.getText().trim());
            patient.setLastName(lastNameField.getText().trim());
            patient.setDateOfBirth(dateOfBirthPicker.getValue());
            
            RadioButton selected = (RadioButton) genderGroup.getSelectedToggle();
            patient.setGender(selected != null ? selected.getText() : "");
            
            patient.setPhone(phoneField.getText().trim());
            patient.setEmail(emailField.getText().trim());
            patient.setAddress(addressField.getText().trim());
            
            if (patientDAO.createPatient(patient)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Patient registered successfully!");
                clearFields();
                loadPatients();
            } else {
                String err = patientDAO.getLastError();
                String msg = "Failed to register patient." + (err != null ? "\n" + err : "");
                showAlert(Alert.AlertType.ERROR, "Error", msg);
            }
        }
    }
    
    @FXML
    private void handleClear() {
        clearFields();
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
        if (dateOfBirthPicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select date of birth.");
            return false;
        }
        if (genderGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select gender.");
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter phone number.");
            return false;
        }
        if (emailField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter email.");
            return false;
        }
        if (addressField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter address.");
            return false;
        }
        return true;
    }
    
    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
        dateOfBirthPicker.setValue(null);
        genderGroup.selectToggle(null);
        phoneField.clear();
        emailField.clear();
        addressField.clear();
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
