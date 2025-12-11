package com.hospital.dao;

import main.java.com.hospital.dao.DatabaseConnection;
import main.java.com.hospital.model.Appointment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class for Appointment CRUD operations.
 */
public class AppointmentDAO {
    // Create a new appointment
    public void create(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, appointment.getPatientId());
            stmt.setInt(2, appointment.getDoctorId());
            stmt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDate()));
            stmt.setString(4, appointment.getStatus());
            stmt.executeUpdate();
        }
    }

    // Read all appointments
    public List<Appointment> readAll() throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT * FROM appointments";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                appointments.add(new Appointment(rs.getInt("id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                        rs.getTimestamp("appointment_date").toLocalDateTime(), rs.getString("status")));
            }
        }
        return appointments;
    }

    // Update an existing appointment
    public void update(Appointment appointment) throws SQLException {
        String sql = "UPDATE appointments SET patient_id=?, doctor_id=?, appointment_date=?, status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, appointment.getPatientId());
            stmt.setInt(2, appointment.getDoctorId());
            stmt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDate()));
            stmt.setString(4, appointment.getStatus());
            stmt.setInt(5, appointment.getId());
            stmt.executeUpdate();
        }
    }

    // Delete an appointment by ID
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM appointments WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // Find an appointment by ID
    public Appointment findById(int id) throws SQLException {
        String sql = "SELECT * FROM appointments WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Appointment(rs.getInt("id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                            rs.getTimestamp("appointment_date").toLocalDateTime(), rs.getString("status"));
                }
            }
        }
        return null;  // Return null if not found
    }
}