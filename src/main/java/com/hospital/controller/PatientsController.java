package com.hospital.controller;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class PatientsController {
    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> genderFilter;

    @FXML
    private Button searchBtn;

    @FXML
    private Button clearBtn;

    @FXML
    private Button deleteBtn;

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

    private PatientDAO patientDAO;
    private ObservableList<Patient> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        patientDAO = new PatientDAO();
        setupTable();
        setupFilters();
        loadPatients();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        dobColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getDateOfBirth() != null ? cell.getValue().getDateOfBirth().toString() : ""));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        patientTable.setRowFactory(tv -> {
            TableRow<Patient> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (!row.isEmpty() && e.getClickCount() == 2) {
                    Patient p = row.getItem();
                    showPatientDetails(p);
                }
            });
            return row;
        });
    }

    private void setupFilters() {
        genderFilter.getItems().addAll("", "Male", "Female", "Other");
        searchBtn.setOnAction(e -> applyFilters());
        clearBtn.setOnAction(e -> {
            searchField.clear();
            genderFilter.getSelectionModel().clearSelection();
            applyFilters();
        });
        deleteBtn.setOnAction(e -> deleteSelectedPatient());
    }

    private void deleteSelectedPatient() {
        Patient selected = patientTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert a = new Alert(Alert.AlertType.WARNING, "Please select a patient to delete.", ButtonType.OK);
            a.setHeaderText("No patient selected");
            a.showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Patient");
        confirm.setHeaderText("Delete patient: " + selected.getFullName());
        confirm.setContentText("Are you sure you want to delete this patient? This action cannot be undone.");
        var res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            boolean ok = patientDAO.deletePatient(selected.getId());
            if (ok) {
                Alert a = new Alert(Alert.AlertType.INFORMATION, "Patient deleted successfully.", ButtonType.OK);
                a.showAndWait();
                loadPatients();
            } else {
                String msg = patientDAO.getLastError();
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setTitle("Delete Failed");
                a.setHeaderText("Failed to delete patient.");
                a.setContentText(msg != null ? msg : "Unknown error");
                a.showAndWait();
            }
        }
    }

    private void loadPatients() {
        List<Patient> patients = patientDAO.getAllPatients();
        masterList.setAll(patients);
        patientTable.setItems(masterList);
    }

    private void applyFilters() {
        String q = searchField.getText();
        String gender = genderFilter.getValue();

        Predicate<Patient> pred = p -> true;
        if (q != null && !q.isBlank()) {
            String low = q.toLowerCase();
            pred = pred.and(p -> (p.getFirstName() != null && p.getFirstName().toLowerCase().contains(low))
                    || (p.getLastName() != null && p.getLastName().toLowerCase().contains(low))
                    || (p.getEmail() != null && p.getEmail().toLowerCase().contains(low))
                    || (p.getPhone() != null && p.getPhone().toLowerCase().contains(low)));
        }
        if (gender != null && !gender.isBlank()) {
            pred = pred.and(p -> p.getGender() != null && p.getGender().equalsIgnoreCase(gender));
        }

        List<Patient> filtered = masterList.stream().filter(pred).collect(Collectors.toList());
        patientTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void showPatientDetails(Patient p) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Patient Details");
        a.setHeaderText(p.getFullName());
        StringBuilder sb = new StringBuilder();
        sb.append("DOB: ").append(p.getDateOfBirth() != null ? p.getDateOfBirth().toString() : "").append("\n");
        sb.append("Gender: ").append(p.getGender()).append("\n");
        sb.append("Phone: ").append(p.getPhone()).append("\n");
        sb.append("Email: ").append(p.getEmail()).append("\n");
        sb.append("Address: ").append(p.getAddress() != null ? p.getAddress() : "");
        a.setContentText(sb.toString());
        a.showAndWait();
    }
}
