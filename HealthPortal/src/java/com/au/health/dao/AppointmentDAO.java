package com.au.health.dao;

import com.au.health.model.Appointment;
import com.au.health.model.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private static final String DB_URL = "jdbc:derby://localhost:1527/health_portal_db";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("org.apache.derby.jdbc.ClientDriver");
        return DriverManager.getConnection(DB_URL);
    }

    public static String generateSalt() {
        byte[] saltBytes = new byte[8];
        SECURE_RANDOM.nextBytes(saltBytes);
        return bytesToHex(saltBytes);
    }

    public static String hashPassword(String plainPassword, String saltHex) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((saltHex + plainPassword).getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public static String createSaltedPasswordHash(String plainPassword) {
        String salt = generateSalt();
        return salt + ":" + hashPassword(plainPassword, salt);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    public boolean createUser(String username, String plainPassword, String fullName, String role) {
        String sql = "INSERT INTO users (username, password_hash, full_name, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, createSaltedPasswordHash(plainPassword));
            ps.setString(3, fullName.trim());
            ps.setString(4, role.trim());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean userExists(Connection conn, String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean hasAnyAppointments(Connection conn) throws SQLException {
        String sql = "SELECT 1 FROM appointments";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    public void seedDefaultData() {
        try (Connection conn = getConnection()) {
            if (!userExists(conn, "student1")) {
                createUser("student1", "pass123", "AHMED AL MANSOORI", "PATIENT");
            }
            if (!userExists(conn, "doctor1")) {
                createUser("doctor1", "pass123", "DR. SARA KHALID", "STAFF");
            }
            if (!hasAnyAppointments(conn)) {
                Appointment initial = new Appointment();
                initial.setPatientUsername("student1");
                initial.setDepartment("General Medicine");
                initial.setAppointmentDate("2026-11-28");
                initial.setSymptoms("Mild fever and headache");
                createAppointment(initial);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public User authenticate(String username, String plainPassword) {
        if (username == null || plainPassword == null) {
            return null;
        }
        String sql = "SELECT user_id, username, password_hash, full_name, role FROM users WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedValue = rs.getString("password_hash");
                    if (storedValue == null || !storedValue.contains(":")) {
                        return null;
                    }
                    String[] parts = storedValue.split(":", 2);
                    String salt = parts[0];
                    String expectedHash = parts[1];
                    String actualHash = hashPassword(plainPassword, salt);

                    byte[] expectedBytes = expectedHash.getBytes(StandardCharsets.UTF_8);
                    byte[] actualBytes = actualHash.getBytes(StandardCharsets.UTF_8);
                    if (MessageDigest.isEqual(expectedBytes, actualBytes)) {
                        return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("role")
                        );
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean createAppointment(Appointment app) {
        String sql = "INSERT INTO appointments (patient_username, department, appointment_date, symptoms, status) VALUES (?, ?, ?, ?, 'PENDING')";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, app.getPatientUsername());
            ps.setString(2, app.getDepartment());
            ps.setString(3, app.getAppointmentDate());
            ps.setString(4, app.getSymptoms());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Appointment> getAppointmentsByPatient(String username) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT appointment_id, patient_username, department, appointment_date, symptoms, status FROM appointments WHERE patient_username = ? ORDER BY appointment_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Appointment(
                        rs.getInt("appointment_id"),
                        rs.getString("patient_username"),
                        rs.getString("department"),
                        rs.getString("appointment_date"),
                        rs.getString("symptoms"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT appointment_id, patient_username, department, appointment_date, symptoms, status FROM appointments ORDER BY appointment_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Appointment(
                    rs.getInt("appointment_id"),
                    rs.getString("patient_username"),
                    rs.getString("department"),
                    rs.getString("appointment_date"),
                    rs.getString("symptoms"),
                    rs.getString("status")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int appointmentId, String newStatus) {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, appointmentId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}