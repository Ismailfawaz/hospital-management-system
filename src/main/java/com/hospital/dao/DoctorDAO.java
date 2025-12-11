package com.hospital.dao;

import com.hospital.model.Doctor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {
    private Connection connection;
    private String lastError;
    
    public DoctorDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT * FROM doctors";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Doctor doctor = new Doctor();
                doctor.setId(rs.getInt("id"));
                String first = null;
                String last = null;
                try { first = rs.getString("first_name"); last = rs.getString("last_name"); } catch (SQLException ex) {}
                if ((first == null || first.isEmpty()) && hasColumn(rs, "name")) {
                    String full = rs.getString("name");
                    if (full != null) {
                        String[] parts = full.split(" ", 2);
                        first = parts[0];
                        last = parts.length > 1 ? parts[1] : "";
                    }
                }
                doctor.setFirstName(first != null ? first : "");
                doctor.setLastName(last != null ? last : "");
                try { doctor.setSpecialization(rs.getString("specialization")); } catch (SQLException ex) {}
                try { doctor.setPhone(rs.getString("phone")); } catch (SQLException ex) {}
                try { doctor.setEmail(rs.getString("email")); } catch (SQLException ex) {}
                try { doctor.setSchedule(rs.getString("schedule")); } catch (SQLException ex) {}
                doctors.add(doctor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return doctors;
    }
    
    public Doctor getDoctorById(int id) {
        String sql = "SELECT * FROM doctors WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Doctor doctor = new Doctor();
                doctor.setId(rs.getInt("id"));
                String first = null;
                String last = null;
                try { first = rs.getString("first_name"); last = rs.getString("last_name"); } catch (SQLException ex) {}
                if ((first == null || first.isEmpty()) && hasColumn(rs, "name")) {
                    String full = rs.getString("name");
                    if (full != null) {
                        String[] parts = full.split(" ", 2);
                        first = parts[0];
                        last = parts.length > 1 ? parts[1] : "";
                    }
                }
                doctor.setFirstName(first != null ? first : "");
                doctor.setLastName(last != null ? last : "");
                try { doctor.setSpecialization(rs.getString("specialization")); } catch (SQLException ex) {}
                try { doctor.setPhone(rs.getString("phone")); } catch (SQLException ex) {}
                try { doctor.setEmail(rs.getString("email")); } catch (SQLException ex) {}
                try { doctor.setSchedule(rs.getString("schedule")); } catch (SQLException ex) {}
                return doctor;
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
    
    public boolean createDoctor(Doctor doctor) {
        String sql = "INSERT INTO doctors (first_name, last_name, specialization, phone, email, schedule) VALUES (?, ?, ?, ?, ?, ?)";
    String paramInfo = String.format("firstName=%s, lastName=%s, specialization=%s, phone=%s, email=%s, schedule=%s",
        doctor.getFirstName(), doctor.getLastName(), doctor.getSpecialization(), doctor.getPhone(), doctor.getEmail(), doctor.getSchedule());
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, doctor.getFirstName());
            stmt.setString(2, doctor.getLastName());
            stmt.setString(3, doctor.getSpecialization());
            stmt.setString(4, doctor.getPhone());
            stmt.setString(5, doctor.getEmail());
            stmt.setString(6, doctor.getSchedule());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        doctor.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.err.println("SQLException while inserting doctor. SQL: " + sql);
            System.err.println("Parameters: " + paramInfo);
            e.printStackTrace();
        }
        return false;
    }

    public String getLastError() {
        return lastError;
    }
    
    public boolean updateDoctor(Doctor doctor) {
        String sql = "UPDATE doctors SET first_name=?, last_name=?, specialization=?, phone=?, email=?, schedule=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, doctor.getFirstName());
            stmt.setString(2, doctor.getLastName());
            stmt.setString(3, doctor.getSpecialization());
            stmt.setString(4, doctor.getPhone());
            stmt.setString(5, doctor.getEmail());
            stmt.setString(6, doctor.getSchedule());
            stmt.setInt(7, doctor.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean deleteDoctor(int id) {
        String sql = "DELETE FROM doctors WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}