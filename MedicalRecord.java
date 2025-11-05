package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class MedicalRecord {
    private Connection connection;
    private Scanner scanner;

    public MedicalRecord(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add medical record for a patient
    public void addMedicalRecord() {
        try {
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();
            scanner.nextLine(); // consume newline

            // Check if patient exists
            if (!checkPatientExists(patientId)) {
                System.out.println("❌ Patient not found!");
                return;
            }

            System.out.print("Enter Medical Record Details (diagnosis, treatment, notes): ");
            String recordData = scanner.nextLine();
            
            System.out.print("Enter Visit History (comma separated visits): ");
            String visitHistory = scanner.nextLine();

            String query = "INSERT INTO medical_record (patient_id, record_data, history) VALUES (?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, patientId);
            ps.setString(2, recordData);
            ps.setString(3, visitHistory);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Medical record added successfully!");
            } else {
                System.out.println("❌ Failed to add medical record.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all medical records for a specific patient
    public void viewMedicalRecords() {
        try {
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();

            String query = "SELECT mr.*, p.name as patient_name " +
                          "FROM medical_record mr " +
                          "JOIN patient p ON mr.patient_id = p.id " +
                          "WHERE mr.patient_id = ? " +
                          "ORDER BY mr.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, patientId);
            
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Medical Records =====");
            boolean hasRecords = false;
            
            while (rs.next()) {
                if (!hasRecords) {
                    System.out.println("Patient: " + rs.getString("patient_name"));
                    System.out.println("+-----+---------------------+--------------------------------+---------------------------+");
                    System.out.println("| ID  | Created Date        | Record Details                 | Visit History             |");
                    System.out.println("+-----+---------------------+--------------------------------+---------------------------+");
                    hasRecords = true;
                }
                
                int id = rs.getInt("id");
                String createdAt = rs.getString("created_at");
                String recordData = rs.getString("record_data");
                String history = rs.getString("history");

                // Truncate long strings for display
                String displayRecord = recordData.length() > 25 ? recordData.substring(0, 25) + "..." : recordData;
                String displayHistory = history.length() > 20 ? history.substring(0, 20) + "..." : history;

                System.out.printf("| %-3d | %-19s | %-30s | %-25s |\n",
                        id, createdAt, displayRecord, displayHistory);
            }
            
            if (hasRecords) {
                System.out.println("+-----+---------------------+--------------------------------+---------------------------+");
            } else {
                System.out.println("❌ No medical records found for this patient.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View detailed medical record
    public void viewDetailedRecord() {
        try {
            System.out.print("Enter Medical Record ID: ");
            int recordId = scanner.nextInt();

            String query = "SELECT mr.*, p.name as patient_name, p.age, p.gender " +
                          "FROM medical_record mr " +
                          "JOIN patient p ON mr.patient_id = p.id " +
                          "WHERE mr.id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, recordId);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n===== Detailed Medical Record =====");
                System.out.println("Record ID: " + rs.getInt("id"));
                System.out.println("Patient: " + rs.getString("patient_name"));
                System.out.println("Age: " + rs.getInt("age") + " | Gender: " + rs.getString("gender"));
                System.out.println("Created Date: " + rs.getString("created_at"));
                System.out.println("Record Details: " + rs.getString("record_data"));
                System.out.println("Visit History: " + rs.getString("history"));
                System.out.println("====================================");
            } else {
                System.out.println("❌ Medical record not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update medical record
    public void updateMedicalRecord() {
        try {
            System.out.print("Enter Medical Record ID to update: ");
            int recordId = scanner.nextInt();
            scanner.nextLine(); // consume newline

            System.out.print("Enter Updated Record Details: ");
            String recordData = scanner.nextLine();
            
            System.out.print("Enter Updated Visit History: ");
            String visitHistory = scanner.nextLine();

            String query = "UPDATE medical_record SET record_data = ?, history = ? WHERE id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, recordData);
            ps.setString(2, visitHistory);
            ps.setInt(3, recordId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Medical record updated successfully!");
            } else {
                System.out.println("❌ Failed to update medical record. Record ID may not exist.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Search medical records by patient name
    public void searchRecordsByPatientName() {
        try {
            System.out.print("Enter Patient Name to search: ");
            String patientName = scanner.next();

            String query = "SELECT mr.*, p.name as patient_name " +
                          "FROM medical_record mr " +
                          "JOIN patient p ON mr.patient_id = p.id " +
                          "WHERE p.name LIKE ? " +
                          "ORDER BY mr.created_at DESC";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, "%" + patientName + "%");
            
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Medical Records Search Results =====");
            boolean hasRecords = false;
            
            while (rs.next()) {
                if (!hasRecords) {
                    System.out.println("+-----+---------------------+------------------+--------------------------------+");
                    System.out.println("| ID  | Created Date        | Patient Name     | Record Details                 |");
                    System.out.println("+-----+---------------------+------------------+--------------------------------+");
                    hasRecords = true;
                }
                
                int id = rs.getInt("id");
                String createdAt = rs.getString("created_at");
                String patient = rs.getString("patient_name");
                String recordData = rs.getString("record_data");

                String displayRecord = recordData.length() > 25 ? recordData.substring(0, 25) + "..." : recordData;

                System.out.printf("| %-3d | %-19s | %-16s | %-30s |\n",
                        id, createdAt, patient, displayRecord);
            }
            
            if (hasRecords) {
                System.out.println("+-----+---------------------+------------------+--------------------------------+");
            } else {
                System.out.println("❌ No medical records found for this patient name.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check if patient exists
    private boolean checkPatientExists(int patientId) {
        try {
            String query = "SELECT id FROM patient WHERE id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
}
