package com.hospital.dao;

import com.hospital.model.Patient;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    private Connection connection;
    private String lastError;
    
    public PatientDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean createPatient(Patient patient) {
        String sql = "INSERT INTO patients (first_name, last_name, date_of_birth, gender, phone, email, address, medical_history) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    String paramInfo = String.format("firstName=%s, lastName=%s, dateOfBirth=%s, gender=%s, phone=%s, email=%s, address=%s, medicalHistory=%s",
        patient.getFirstName(), patient.getLastName(), patient.getDateOfBirth(), patient.getGender(), patient.getPhone(), patient.getEmail(), patient.getAddress(), patient.getMedicalHistory());
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, patient.getFirstName());
            stmt.setString(2, patient.getLastName());
            stmt.setDate(3, Date.valueOf(patient.getDateOfBirth()));
            stmt.setString(4, patient.getGender());
            stmt.setString(5, patient.getPhone());
            stmt.setString(6, patient.getEmail());
            stmt.setString(7, patient.getAddress());
            stmt.setString(8, patient.getMedicalHistory());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        patient.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.err.println("SQLException while inserting patient. SQL: " + sql);
            System.err.println("Parameters: " + paramInfo);
            e.printStackTrace();
        }
        return false;
    }

    public String getLastError() {
        return lastError;
    }

    public boolean deletePatient(int id) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.err.println("SQLException while deleting patient. SQL: " + sql);
            System.err.println("patientId=" + id);
            e.printStackTrace();
        }
        return false;
    }
    
    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patients";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Patient patient = new Patient();
                patient.setId(rs.getInt("id"));
                // Support legacy single 'name' column or new first_name/last_name
                String first = null;
                String last = null;
                try {
                    first = rs.getString("first_name");
                    last = rs.getString("last_name");
                } catch (SQLException ex) {
                    // ignore, try legacy
                }
                if ((first == null || first.isEmpty()) && hasColumn(rs, "name")) {
                    String full = rs.getString("name");
                    if (full != null) {
                        String[] parts = full.split(" ", 2);
                        first = parts[0];
                        last = parts.length > 1 ? parts[1] : "";
                    }
                }
                patient.setFirstName(first != null ? first : "");
                patient.setLastName(last != null ? last : "");
                Date dob = null;
                try {
                    dob = rs.getDate("date_of_birth");
                } catch (SQLException ex) {
                    // ignore
                }
                if (dob != null) {
                    patient.setDateOfBirth(dob.toLocalDate());
                }
                try { patient.setGender(rs.getString("gender")); } catch (SQLException ex) {}
                try { patient.setPhone(rs.getString("phone")); } catch (SQLException ex) {}
                try { patient.setEmail(rs.getString("email")); } catch (SQLException ex) {}
                try { patient.setAddress(rs.getString("address")); } catch (SQLException ex) {}
                try { patient.setMedicalHistory(rs.getString("medical_history")); } catch (SQLException ex) {}
                patients.add(patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
    
    public Patient getPatientById(int id) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Patient patient = new Patient();
                patient.setId(rs.getInt("id"));
                String first = null;
                String last = null;
                try {
                    first = rs.getString("first_name");
                    last = rs.getString("last_name");
                } catch (SQLException ex) {}
                if ((first == null || first.isEmpty()) && hasColumn(rs, "name")) {
                    String full = rs.getString("name");
                    if (full != null) {
                        String[] parts = full.split(" ", 2);
                        first = parts[0];
                        last = parts.length > 1 ? parts[1] : "";
                    }
                }
                patient.setFirstName(first != null ? first : "");
                patient.setLastName(last != null ? last : "");
                try { Date dob = rs.getDate("date_of_birth"); if (dob != null) patient.setDateOfBirth(dob.toLocalDate()); } catch (SQLException ex) {}
                try { patient.setGender(rs.getString("gender")); } catch (SQLException ex) {}
                try { patient.setPhone(rs.getString("phone")); } catch (SQLException ex) {}
                try { patient.setEmail(rs.getString("email")); } catch (SQLException ex) {}
                try { patient.setAddress(rs.getString("address")); } catch (SQLException ex) {}
                try { patient.setMedicalHistory(rs.getString("medical_history")); } catch (SQLException ex) {}
                return patient;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean hasColumn(ResultSet rs, String columnName) {
        try {
            rs.findColumn(columnName);
            return true;
        } catch (SQLException ex) {
            return false;
        }
    }
}
