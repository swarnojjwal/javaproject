package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Prescription {
    private Connection connection;
    private Scanner scanner;

    public Prescription(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add prescription
    public void addPrescription() {
        try {
            System.out.print("Enter Appointment ID: ");
            int appointmentId = scanner.nextInt();
            System.out.print("Enter Medication ID: ");
            int medicationId = scanner.nextInt();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Dosage Instructions: ");
            String dosageInstructions = scanner.nextLine();
            System.out.print("Enter Duration (e.g., 7 days, 2 weeks): ");
            String duration = scanner.nextLine();

            String query = "INSERT INTO prescription (appointment_id, medication_id, dosage_instructions, duration) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, appointmentId);
            ps.setInt(2, medicationId);
            ps.setString(3, dosageInstructions);
            ps.setString(4, duration);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Prescription added successfully!");
                
                // Update pharmacy stock
                updateMedicationStock(medicationId);
            } else {
                System.out.println("❌ Failed to add prescription.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View prescriptions for a patient
    public void viewPatientPrescriptions() {
        try {
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();

            String query = "SELECT pr.*, p.name as patient_name, m.name as medication_name, " +
                          "a.appointment_date, dr.name as doctor_name " +
                          "FROM prescription pr " +
                          "JOIN appointment a ON pr.appointment_id = a.id " +
                          "JOIN patient p ON a.patient_id = p.id " +
                          "JOIN doctor dr ON a.doctor_id = dr.id " +
                          "JOIN pharmacy m ON pr.medication_id = m.id " +
                          "WHERE p.id = ? " +
                          "ORDER BY pr.prescribed_date DESC";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, patientId);
            
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Patient Prescriptions =====");
            boolean hasPrescriptions = false;
            
            while (rs.next()) {
                if (!hasPrescriptions) {
                    System.out.println("Patient: " + rs.getString("patient_name"));
                    System.out.println("+-----+---------------------+------------------+------------------+----------------------+------------------+");
                    System.out.println("| ID  | Prescribed Date     | Medication       | Doctor           | Dosage Instructions  | Duration         |");
                    System.out.println("+-----+---------------------+------------------+------------------+----------------------+------------------+");
                    hasPrescriptions = true;
                }
                
                int id = rs.getInt("id");
                String prescribedDate = rs.getString("prescribed_date");
                String medicationName = rs.getString("medication_name");
                String doctorName = rs.getString("doctor_name");
                String dosageInstructions = rs.getString("dosage_instructions");
                String duration = rs.getString("duration");

                String displayMedication = medicationName.length() > 15 ? medicationName.substring(0, 15) + "..." : medicationName;
                String displayDoctor = doctorName.length() > 15 ? doctorName.substring(0, 15) + "..." : doctorName;
                String displayDosage = dosageInstructions.length() > 18 ? dosageInstructions.substring(0, 18) + "..." : dosageInstructions;

                System.out.printf("| %-3d | %-19s | %-16s | %-16s | %-20s | %-16s |\n",
                        id, prescribedDate, displayMedication, displayDoctor, displayDosage, duration);
            }
            
            if (hasPrescriptions) {
                System.out.println("+-----+---------------------+------------------+------------------+----------------------+------------------+");
            } else {
                System.out.println("❌ No prescriptions found for this patient.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all prescriptions
    public void viewAllPrescriptions() {
        try {
            String query = "SELECT pr.*, p.name as patient_name, m.name as medication_name, " +
                          "dr.name as doctor_name " +
                          "FROM prescription pr " +
                          "JOIN appointment a ON pr.appointment_id = a.id " +
                          "JOIN patient p ON a.patient_id = p.id " +
                          "JOIN doctor dr ON a.doctor_id = dr.id " +
                          "JOIN pharmacy m ON pr.medication_id = m.id " +
                          "ORDER BY pr.prescribed_date DESC";
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== All Prescriptions =====");
            System.out.println("+-----+---------------------+------------------+------------------+------------------+------------------+");
            System.out.println("| ID  | Prescribed Date     | Patient          | Medication       | Doctor           | Duration         |");
            System.out.println("+-----+---------------------+------------------+------------------+------------------+------------------+");

            while (rs.next()) {
                int id = rs.getInt("id");
                String prescribedDate = rs.getString("prescribed_date");
                String patientName = rs.getString("patient_name");
                String medicationName = rs.getString("medication_name");
                String doctorName = rs.getString("doctor_name");
                String duration = rs.getString("duration");

                String displayPatient = patientName.length() > 15 ? patientName.substring(0, 15) + "..." : patientName;
                String displayMedication = medicationName.length() > 15 ? medicationName.substring(0, 15) + "..." : medicationName;
                String displayDoctor = doctorName.length() > 15 ? doctorName.substring(0, 15) + "..." : doctorName;

                System.out.printf("| %-3d | %-19s | %-16s | %-16s | %-16s | %-16s |\n",
                        id, prescribedDate, displayPatient, displayMedication, displayDoctor, duration);
            }
            System.out.println("+-----+---------------------+------------------+------------------+------------------+------------------+");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update medication stock when prescribed
    private void updateMedicationStock(int medicationId) {
        try {
            String query = "UPDATE pharmacy SET quantity = quantity - 1 WHERE id = ? AND quantity > 0";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, medicationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
}
