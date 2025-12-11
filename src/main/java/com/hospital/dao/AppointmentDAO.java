package com.hospital.dao;

import com.hospital.model.Appointment;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    private Connection connection;
    private String lastError;
    
    public AppointmentDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }
    
    public boolean createAppointment(Appointment appointment) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date_time, status, reason, notes) VALUES (?, ?, ?, ?, ?, ?)";
        String paramInfo = String.format("patientId=%s, doctorId=%s, appointmentDateTime=%s, status=%s, reason=%s, notes=%s",
                appointment.getPatientId(), appointment.getDoctorId(), appointment.getAppointmentDateTime(), appointment.getStatus(), appointment.getReason(), appointment.getNotes());
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, appointment.getPatientId());
            stmt.setInt(2, appointment.getDoctorId());
            stmt.setTimestamp(3, Timestamp.valueOf(appointment.getAppointmentDateTime()));
            stmt.setString(4, appointment.getStatus());
            stmt.setString(5, appointment.getReason());
            stmt.setString(6, appointment.getNotes());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        appointment.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.err.println("SQLException while inserting appointment. SQL: " + sql);
            System.err.println("Parameters: " + paramInfo);
            e.printStackTrace();
        }
        return false;
    }

    public String getLastError() {
        return lastError;
    }
    
    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = new ArrayList<>();
        String sql = "SELECT * FROM appointments";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Appointment appointment = new Appointment();
                appointment.setId(rs.getInt("id"));
                appointment.setPatientId(rs.getInt("patient_id"));
                appointment.setDoctorId(rs.getInt("doctor_id"));
                Timestamp timestamp = rs.getTimestamp("appointment_date_time");
                if (timestamp != null) {
                    appointment.setAppointmentDateTime(timestamp.toLocalDateTime());
                }
                appointment.setStatus(rs.getString("status"));
                appointment.setReason(rs.getString("reason"));
                appointment.setNotes(rs.getString("notes"));
                appointments.add(appointment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }
    
    public boolean updateAppointmentStatus(int appointmentId, String status) {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, appointmentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
