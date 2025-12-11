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

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AppointmentsController {
    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private ComboBox<String> doctorFilter;

    @FXML
    private Button searchBtn;

    @FXML
    private Button clearBtn;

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
    private ObservableList<Appointment> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        appointmentDAO = new AppointmentDAO();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();

        setupTable();
        setupFilters();
        loadAppointments();
        populateDoctorFilter();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        patientColumn.setCellValueFactory(cellData -> {
            Patient p = patientDAO.getPatientById(cellData.getValue().getPatientId());
            return new javafx.beans.property.SimpleStringProperty(p != null ? p.getFullName() : "Unknown");
        });
        doctorColumn.setCellValueFactory(cellData -> {
            Doctor d = doctorDAO.getDoctorById(cellData.getValue().getDoctorId());
            return new javafx.beans.property.SimpleStringProperty(d != null ? d.getFullName() : "Unknown");
        });
        dateTimeColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getAppointmentDateTime() != null ? cellData.getValue().getAppointmentDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : ""));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void setupFilters() {
        statusFilter.getItems().addAll("", "SCHEDULED", "COMPLETED", "CANCELLED");
        searchBtn.setOnAction(e -> applyFilters());
        clearBtn.setOnAction(e -> {
            searchField.clear();
            statusFilter.getSelectionModel().clearSelection();
            doctorFilter.getSelectionModel().clearSelection();
            applyFilters();
        });
    }

    private void populateDoctorFilter() {
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        ObservableList<String> list = FXCollections.observableArrayList();
        list.add("");
        doctors.forEach(d -> list.add(d.getFullName()));
        doctorFilter.setItems(list);
    }

    private void loadAppointments() {
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        masterList.setAll(appointments);
        appointmentTable.setItems(masterList);
    }

    private void applyFilters() {
        String q = searchField.getText();
        String status = statusFilter.getValue();
        String doctorName = doctorFilter.getValue();

        Predicate<Appointment> pred = a -> true;
        if (q != null && !q.isBlank()) {
            String low = q.toLowerCase();
            pred = pred.and(a -> {
                Patient p = patientDAO.getPatientById(a.getPatientId());
                Doctor d = doctorDAO.getDoctorById(a.getDoctorId());
                return (p != null && p.getFullName().toLowerCase().contains(low))
                        || (d != null && d.getFullName().toLowerCase().contains(low))
                        || (a.getReason() != null && a.getReason().toLowerCase().contains(low));
            });
        }
        if (status != null && !status.isBlank()) {
            pred = pred.and(a -> a.getStatus() != null && a.getStatus().equalsIgnoreCase(status));
        }
        if (doctorName != null && !doctorName.isBlank()) {
            pred = pred.and(a -> {
                Doctor d = doctorDAO.getDoctorById(a.getDoctorId());
                return d != null && d.getFullName().equalsIgnoreCase(doctorName);
            });
        }

        List<Appointment> filtered = masterList.stream().filter(pred).collect(Collectors.toList());
        appointmentTable.setItems(FXCollections.observableArrayList(filtered));
    }

}
