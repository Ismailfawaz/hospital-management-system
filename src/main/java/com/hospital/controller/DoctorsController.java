package com.hospital.controller;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class DoctorsController {
    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> specializationFilter;

    @FXML
    private Button searchBtn;

    @FXML
    private Button clearBtn;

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
    private ObservableList<Doctor> masterList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        doctorDAO = new DoctorDAO();
        setupTable();
        setupFilters();
        loadDoctors();
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        specializationColumn.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        doctorTable.setRowFactory(tv -> {
            TableRow<Doctor> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (!row.isEmpty() && e.getClickCount() == 2) {
                    Doctor d = row.getItem();
                    showDoctorDetails(d);
                }
            });
            return row;
        });
    }

    private void setupFilters() {
        specializationFilter.getItems().addAll("");
        // populate specializations from DB
        List<Doctor> docs = doctorDAO.getAllDoctors();
        for (Doctor d : docs) {
            if (d.getSpecialization() != null && !specializationFilter.getItems().contains(d.getSpecialization())) {
                specializationFilter.getItems().add(d.getSpecialization());
            }
        }
        searchBtn.setOnAction(e -> applyFilters());
        clearBtn.setOnAction(e -> {
            searchField.clear();
            specializationFilter.getSelectionModel().clearSelection();
            applyFilters();
        });
    }

    private void loadDoctors() {
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        masterList.setAll(doctors);
        doctorTable.setItems(masterList);
    }

    private void applyFilters() {
        String q = searchField.getText();
        String spec = specializationFilter.getValue();

        Predicate<Doctor> pred = d -> true;
        if (q != null && !q.isBlank()) {
            String low = q.toLowerCase();
            pred = pred.and(d -> (d.getFirstName() != null && d.getFirstName().toLowerCase().contains(low))
                    || (d.getLastName() != null && d.getLastName().toLowerCase().contains(low))
                    || (d.getEmail() != null && d.getEmail().toLowerCase().contains(low))
                    || (d.getPhone() != null && d.getPhone().toLowerCase().contains(low))
                    || (d.getSpecialization() != null && d.getSpecialization().toLowerCase().contains(low)));
        }
        if (spec != null && !spec.isBlank()) {
            pred = pred.and(d -> d.getSpecialization() != null && d.getSpecialization().equalsIgnoreCase(spec));
        }

        List<Doctor> filtered = masterList.stream().filter(pred).collect(Collectors.toList());
        doctorTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void showDoctorDetails(Doctor d) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Doctor Details");
        a.setHeaderText(d.getFullName());
        StringBuilder sb = new StringBuilder();
        sb.append("Specialization: ").append(d.getSpecialization()).append("\n");
        sb.append("Phone: ").append(d.getPhone()).append("\n");
        sb.append("Email: ").append(d.getEmail()).append("\n");
        sb.append("Schedule: ").append(d.getSchedule() != null ? d.getSchedule() : "");
        a.setContentText(sb.toString());
        a.showAndWait();
    }
}
