package com.hospital.controller;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class AppointmentSchedulerController {
    @FXML
    private ComboBox<Patient> patientComboBox;
    
    @FXML
    private ComboBox<Doctor> doctorComboBox;
    
    @FXML
    private DatePicker appointmentDatePicker;
    
    @FXML
    private Spinner<Integer> hourSpinner;
    
    @FXML
    private Spinner<Integer> minuteSpinner;
    
    @FXML
    private TextField reasonField;
    
    @FXML
    private TextArea notesArea;
    
    @FXML
    private TableView<Appointment> appointmentTable;
    
    @FXML
    private TableColumn<Appointment, Integer> idColumn;
    
    @FXML
    private TableColumn<Appointment, String> patientColumn;
    
    @FXML
    private TableColumn<Appointment, String> doctorColumn;
    
    @FXML
    private TableColumn<Appointment, String> dateTimeColumn;
    
    @FXML
    private TableColumn<Appointment, String> statusColumn;
    
    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    
    @FXML
    public void initialize() {
        appointmentDAO = new AppointmentDAO();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        
        loadPatients();
        loadDoctors();
        setupTable();
        loadAppointments();
        
        appointmentDatePicker.setValue(LocalDate.now());
        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));
    }
    
    private void loadPatients() {
        List<Patient> patients = patientDAO.getAllPatients();
        ObservableList<Patient> patientList = FXCollections.observableArrayList(patients);
        patientComboBox.setItems(patientList);
        patientComboBox.setCellFactory(param -> new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName());
                }
            }
        });
        patientComboBox.setButtonCell(new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName());
                }
            }
        });
    }
    
    private void loadDoctors() {
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        ObservableList<Doctor> doctorList = FXCollections.observableArrayList(doctors);
        doctorComboBox.setItems(doctorList);
        doctorComboBox.setCellFactory(param -> new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName() + " - " + item.getSpecialization());
                }
            }
        });
        doctorComboBox.setButtonCell(new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName() + " - " + item.getSpecialization());
                }
            }
        });
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        patientColumn.setCellValueFactory(cellData -> {
            Patient patient = patientDAO.getPatientById(cellData.getValue().getPatientId());
            return new javafx.beans.property.SimpleStringProperty(
                patient != null ? patient.getFullName() : "Unknown"
            );
        });
        doctorColumn.setCellValueFactory(cellData -> {
            Doctor doctor = doctorDAO.getDoctorById(cellData.getValue().getDoctorId());
            return new javafx.beans.property.SimpleStringProperty(
                doctor != null ? doctor.getFullName() : "Unknown"
            );
        });
        dateTimeColumn.setCellValueFactory(cellData -> {
            LocalDateTime dt = cellData.getValue().getAppointmentDateTime();
            return new javafx.beans.property.SimpleStringProperty(
                dt != null ? dt.toString() : ""
            );
        });
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }
    
    private void loadAppointments() {
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        ObservableList<Appointment> appointmentList = FXCollections.observableArrayList(appointments);
        appointmentTable.setItems(appointmentList);
    }
    
    @FXML
    private void handleSchedule() {
        if (validateFields()) {
            Patient selectedPatient = patientComboBox.getValue();
            Doctor selectedDoctor = doctorComboBox.getValue();
            LocalDate date = appointmentDatePicker.getValue();
            LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
            LocalDateTime appointmentDateTime = LocalDateTime.of(date, time);
            
            Appointment appointment = new Appointment();
            appointment.setPatientId(selectedPatient.getId());
            appointment.setDoctorId(selectedDoctor.getId());
            appointment.setAppointmentDateTime(appointmentDateTime);
            appointment.setReason(reasonField.getText().trim());
            appointment.setNotes(notesArea.getText().trim());
            appointment.setStatus("SCHEDULED");
            
            if (appointmentDAO.createAppointment(appointment)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Appointment scheduled successfully!");
                clearFields();
                loadAppointments();
            } else {
                String err = appointmentDAO.getLastError();
                String msg = "Failed to schedule appointment." + (err != null ? "\n" + err : "");
                showAlert(Alert.AlertType.ERROR, "Error", msg);
            }
        }
    }
    
    @FXML
    private void handleCancel() {
        Appointment selected = appointmentTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (appointmentDAO.updateAppointmentStatus(selected.getId(), "CANCELLED")) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Appointment cancelled.");
                loadAppointments();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to cancel appointment.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select an appointment to cancel.");
        }
    }
    
    private boolean validateFields() {
        if (patientComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select a patient.");
            return false;
        }
        if (doctorComboBox.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select a doctor.");
            return false;
        }
        if (appointmentDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select appointment date.");
            return false;
        }
        if (reasonField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter reason for appointment.");
            return false;
        }
        return true;
    }
    
    private void clearFields() {
        patientComboBox.setValue(null);
        doctorComboBox.setValue(null);
        appointmentDatePicker.setValue(LocalDate.now());
        hourSpinner.getValueFactory().setValue(9);
        minuteSpinner.getValueFactory().setValue(0);
        reasonField.clear();
        notesArea.clear();
    }
    
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
