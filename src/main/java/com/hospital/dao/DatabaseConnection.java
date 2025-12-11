package com.hospital.dao;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hospital_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Fawaz0901";
    
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection established successfully.");
            // Ensure DB schema exists and has expected columns; if not, try to migrate by adding missing columns
            try {
                ensureSchema();
            } catch (Exception e) {
                System.err.println("Failed to verify/initialize database schema:");
                e.printStackTrace();
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Failed to connect to database. Please ensure MySQL is running and database exists.");
            e.printStackTrace();
        }
    }

    private boolean columnExists(String tableName, String columnName) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        try (var rs = meta.getColumns(null, null, tableName, columnName)) {
            return rs.next();
        }
    }

    private void runSetupScript() {
        File script = new File("database_setup.sql");
        if (!script.exists()) {
            // try relative to working directory of jar/class
            script = new File(System.getProperty("user.dir"), "database_setup.sql");
        }
        if (!script.exists()) {
            System.err.println("Setup script database_setup.sql not found at " + script.getAbsolutePath());
            return;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(script))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // skip comments
                line = line.trim();
                if (line.startsWith("--") || line.isEmpty()) continue;
                sb.append(line).append(" ");
            }
            // naive split by semicolon
            String[] statements = sb.toString().split(";");
            try (Statement stmt = connection.createStatement()) {
                for (String raw : statements) {
                    String sql = raw.trim();
                    if (sql.isEmpty()) continue;
                    try {
                        stmt.execute(sql);
                    } catch (SQLException e) {
                        // print and continue; script may contain statements that fail if objects already exist
                        System.err.println("Error executing SQL statement: " + sql);
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to read/execute setup script: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void ensureSchema() {
        // Define required columns and their SQL definitions for patients and doctors
        Map<String, String> patientCols = new LinkedHashMap<>();
        patientCols.put("first_name", "VARCHAR(50) NOT NULL");
        patientCols.put("last_name", "VARCHAR(50) NOT NULL");
    // make date_of_birth nullable to avoid failures when existing rows lack valid dates
    patientCols.put("date_of_birth", "DATE NULL");
    patientCols.put("gender", "VARCHAR(10) NULL");
        patientCols.put("phone", "VARCHAR(20)");
        patientCols.put("email", "VARCHAR(100)");
        patientCols.put("address", "TEXT");
        patientCols.put("medical_history", "TEXT");
        patientCols.put("created_at", "TIMESTAMP DEFAULT CURRENT_TIMESTAMP");

        Map<String, String> doctorCols = new LinkedHashMap<>();
        doctorCols.put("first_name", "VARCHAR(50) NOT NULL");
        doctorCols.put("last_name", "VARCHAR(50) NOT NULL");
        doctorCols.put("specialization", "VARCHAR(100)");
        doctorCols.put("phone", "VARCHAR(20)");
        doctorCols.put("email", "VARCHAR(100)");
        doctorCols.put("schedule", "VARCHAR(255)");
        doctorCols.put("created_at", "TIMESTAMP DEFAULT CURRENT_TIMESTAMP");

        try (Statement stmt = connection.createStatement()) {
            // Create tables if they don't exist (safe, no sample data)
            String createPatients = "CREATE TABLE IF NOT EXISTS patients (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "first_name VARCHAR(50) NOT NULL, " +
                    "last_name VARCHAR(50) NOT NULL, " +
                    "date_of_birth DATE NULL, " +
                    "gender VARCHAR(10) NULL, " +
                    "phone VARCHAR(20), " +
                    "email VARCHAR(100), " +
                    "address TEXT, " +
                    "medical_history TEXT, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createPatients);

            String createDoctors = "CREATE TABLE IF NOT EXISTS doctors (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "first_name VARCHAR(50) NOT NULL, " +
                    "last_name VARCHAR(50) NOT NULL, " +
                    "specialization VARCHAR(100), " +
                    "phone VARCHAR(20), " +
                    "email VARCHAR(100), " +
                    "schedule VARCHAR(255), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createDoctors);

            String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "role VARCHAR(20) NOT NULL DEFAULT 'STAFF', " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createUsers);

        // Make appointment_date_time nullable to avoid altering failures when existing rows are present
        String createAppointments = "CREATE TABLE IF NOT EXISTS appointments (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "patient_id INT NOT NULL, " +
            "doctor_id INT NOT NULL, " +
            "appointment_date_time DATETIME NULL, " +
            "status VARCHAR(20) DEFAULT 'SCHEDULED', " +
            "reason VARCHAR(255), " +
            "notes TEXT, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";
            stmt.execute(createAppointments);

            String createBilling = "CREATE TABLE IF NOT EXISTS billing (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "patient_id INT NOT NULL, " +
                    "appointment_id INT, " +
                    "amount DECIMAL(10,2) NOT NULL, " +
                    "payment_status VARCHAR(20) DEFAULT 'PENDING', " +
                    "billing_date DATE NOT NULL, " +
                    "description TEXT, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createBilling);

            String createStaff = "CREATE TABLE IF NOT EXISTS staff (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "first_name VARCHAR(50) NOT NULL, " +
                    "last_name VARCHAR(50) NOT NULL, " +
                    "position VARCHAR(50), " +
                    "phone VARCHAR(20), " +
                    "email VARCHAR(100), " +
                    "department VARCHAR(50), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createStaff);

            // Now ensure any missing columns are added for existing tables
            // Patients
            for (Map.Entry<String, String> entry : patientCols.entrySet()) {
                String col = entry.getKey();
                String def = entry.getValue();
                try {
                    if (!columnExists("patients", col)) {
                        String sql = "ALTER TABLE patients ADD COLUMN " + col + " " + def;
                        System.out.println("Adding missing column to patients: " + col);
                        stmt.execute(sql);
                    }
                } catch (SQLException e) {
                    System.err.println("Failed to add column " + col + " to patients: " + e.getMessage());
                }
            }

            // Doctors
            for (Map.Entry<String, String> entry : doctorCols.entrySet()) {
                String col = entry.getKey();
                String def = entry.getValue();
                try {
                    if (!columnExists("doctors", col)) {
                        String sql = "ALTER TABLE doctors ADD COLUMN " + col + " " + def;
                        System.out.println("Adding missing column to doctors: " + col);
                        stmt.execute(sql);
                    }
                } catch (SQLException e) {
                    System.err.println("Failed to add column " + col + " to doctors: " + e.getMessage());
                }
            }
            // Relax strict NOT NULL constraints for existing columns that lack defaults
            relaxNotNullConstraints("patients");
            relaxNotNullConstraints("doctors");
            // Also relax constraints on appointments to avoid insert failures when legacy schema required a default
            relaxNotNullConstraints("appointments");
            // Ensure appointments table has required columns (in case of legacy schema differences)
            Map<String, String> appointmentCols = new LinkedHashMap<>();
            appointmentCols.put("patient_id", "INT NOT NULL");
            appointmentCols.put("doctor_id", "INT NOT NULL");
            appointmentCols.put("appointment_date_time", "DATETIME NULL");
            appointmentCols.put("status", "VARCHAR(20) DEFAULT 'SCHEDULED'");
            appointmentCols.put("reason", "VARCHAR(255)");
            appointmentCols.put("notes", "TEXT");
            for (Map.Entry<String, String> entry : appointmentCols.entrySet()) {
                String col = entry.getKey();
                String def = entry.getValue();
                try {
                    if (!columnExists("appointments", col)) {
                        String sql = "ALTER TABLE appointments ADD COLUMN " + col + " " + def;
                        System.out.println("Adding missing column to appointments: " + col);
                        stmt.execute(sql);
                    }
                } catch (SQLException e) {
                    System.err.println("Failed to add column " + col + " to appointments: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error while ensuring schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Relax NOT NULL constraints for columns that have no default and are not auto-increment/PK.
     * This helps when the existing schema has required columns (e.g. `name`) that the app
     * doesn't provide values for. We change such columns to allow NULL to avoid insert failures.
     */
    private void relaxNotNullConstraints(String tableName) {
        String sql = "SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, EXTRA " +
                "FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + tableName + "'";
        try (var stmt = connection.createStatement(); var rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String col = rs.getString("COLUMN_NAME");
                String colType = rs.getString("COLUMN_TYPE");
                String isNullable = rs.getString("IS_NULLABLE");
                String colDefault = rs.getString("COLUMN_DEFAULT");
                String extra = rs.getString("EXTRA");

                if ("NO".equalsIgnoreCase(isNullable) && colDefault == null && (extra == null || !extra.toLowerCase().contains("auto_increment")) && !"id".equalsIgnoreCase(col)) {
                    String alter = String.format("ALTER TABLE %s MODIFY COLUMN `%s` %s NULL", tableName, col, colType);
                    try (var alterStmt = connection.createStatement()) {
                        System.out.println("Relaxing NOT NULL on " + tableName + "." + col + " using: " + alter);
                        alterStmt.execute(alter);
                    } catch (SQLException ex) {
                        System.err.println("Failed to relax NOT NULL on " + tableName + "." + col + ": " + ex.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking columns for " + tableName + ": " + e.getMessage());
        }
    }
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
