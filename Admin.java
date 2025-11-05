package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Admin {
    private Connection connection;
    private Scanner scanner;

    public Admin(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add new doctor
    public void addDoctor() {
        try {
            System.out.print("Enter Doctor ID: ");
            String doctorId = scanner.next();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Doctor Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Specialization: ");
            String specialization = scanner.nextLine();
            System.out.print("Enter Specialization Level (Junior/Senior/Consultant): ");
            String specializationLevel = scanner.nextLine();
            System.out.print("Enter Department ID (optional, press 0 if none): ");
            int departmentId = scanner.nextInt();

            String query = "INSERT INTO doctor (doctor_id, name, specialization, specialization_level, department_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, doctorId);
            ps.setString(2, name);
            ps.setString(3, specialization);
            ps.setString(4, specializationLevel);
            if (departmentId == 0) {
                ps.setNull(5, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, departmentId);
            }

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Doctor added successfully!");
            } else {
                System.out.println("❌ Failed to add doctor.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Reassign doctor to different department
    public void reassignDoctor() {
        try {
            System.out.print("Enter Doctor ID to reassign: ");
            String doctorId = scanner.next();
            System.out.print("Enter New Department ID: ");
            int departmentId = scanner.nextInt();

            String query = "UPDATE doctor SET department_id = ? WHERE doctor_id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, departmentId);
            ps.setString(2, doctorId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Doctor reassigned successfully!");
            } else {
                System.out.println("❌ Failed to reassign doctor. Check if doctor exists.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all system data
    public void viewAll() {
        try {
            System.out.println("\n===== SYSTEM OVERVIEW =====");
            
            // Count patients
            String patientQuery = "SELECT COUNT(*) as count FROM patient";
            PreparedStatement ps1 = connection.prepareStatement(patientQuery);
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) {
                System.out.println("Total Patients: " + rs1.getInt("count"));
            }

            // Count doctors
            String doctorQuery = "SELECT COUNT(*) as count FROM doctor";
            PreparedStatement ps2 = connection.prepareStatement(doctorQuery);
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) {
                System.out.println("Total Doctors: " + rs2.getInt("count"));
            }

            // Count appointments
            String appointmentQuery = "SELECT COUNT(*) as count FROM appointment";
            PreparedStatement ps3 = connection.prepareStatement(appointmentQuery);
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) {
                System.out.println("Total Appointments: " + rs3.getInt("count"));
            }

            // Count medications
            String medQuery = "SELECT COUNT(*) as count FROM pharmacy";
            PreparedStatement ps4 = connection.prepareStatement(medQuery);
            ResultSet rs4 = ps4.executeQuery();
            if (rs4.next()) {
                System.out.println("Total Medications: " + rs4.getInt("count"));
            }

            // Count departments
            String deptQuery = "SELECT COUNT(*) as count FROM department";
            PreparedStatement ps5 = connection.prepareStatement(deptQuery);
            ResultSet rs5 = ps5.executeQuery();
            if (rs5.next()) {
                System.out.println("Total Departments: " + rs5.getInt("count"));
            }

            System.out.println("===========================");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View system logs (if available)
    public void viewSystemLogs() {
        try {
            String query = "SELECT * FROM logs ORDER BY timestamp DESC LIMIT 20";
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== RECENT SYSTEM LOGS =====");
            System.out.println("+-----+---------------------+--------------------------------+");
            System.out.println("| ID  | Timestamp           | Action                         |");
            System.out.println("+-----+---------------------+--------------------------------+");

            boolean hasLogs = false;
            while (rs.next()) {
                hasLogs = true;
                int id = rs.getInt("id");
                String timestamp = rs.getString("timestamp");
                String action = rs.getString("action");

                String displayAction = action.length() > 25 ? action.substring(0, 25) + "..." : action;
                System.out.printf("| %-3d | %-19s | %-30s |\n", id, timestamp, displayAction);
            }

            if (hasLogs) {
                System.out.println("+-----+---------------------+--------------------------------+");
            } else {
                System.out.println("No system logs available.");
            }
        } catch (SQLException e) {
            System.out.println("Logs table not available or empty.");
        }
    }

    // Remove doctor from system
    public void removeDoctor() {
        try {
            System.out.print("Enter Doctor ID to remove: ");
            String doctorId = scanner.next();

            String query = "DELETE FROM doctor WHERE doctor_id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, doctorId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Doctor removed successfully!");
            } else {
                System.out.println("❌ Doctor not found or could not be removed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
}
