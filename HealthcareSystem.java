package Healthcaresystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class HealthcareSystem  {

    // Database connection details
    private static final String URL = "jdbc:mysql://localhost:3306/hospital"; 
    private static final String USERNAME = "root";
    private static final String PASSWORD = "swarno";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        Scanner scanner = new Scanner(System.in);

        try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {

            Patient patient = new Patient(connection, scanner);
            Doctor doctor = new Doctor(connection, scanner);
            Pharmacy pharmacy = new Pharmacy(connection, scanner);
            Department department = new Department(connection, scanner);
            MedicalRecord medicalRecord = new MedicalRecord(connection, scanner);
            Disease disease = new Disease(connection, scanner);
            Admin admin = new Admin(connection, scanner);
            Prescription prescription = new Prescription(connection, scanner);
            SensorData sensorData = new SensorData(connection, scanner);

            while (true) {
                System.out.println("\n===== HEALTHCARE SYSTEM =====");
                System.out.println("=== PATIENT MANAGEMENT ===");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. Book Appointment");
                System.out.println("=== DOCTOR MANAGEMENT ===");
                System.out.println("4. View Doctors");
                System.out.println("5. Add Doctor (Admin)");
                System.out.println("6. Reassign Doctor (Admin)");
                System.out.println("7. Remove Doctor (Admin)");
                System.out.println("=== PHARMACY ===");
                System.out.println("8. Add Medication");
                System.out.println("9. View Medications");
                System.out.println("10. Check Medication Stock");
                System.out.println("=== DEPARTMENT ===");
                System.out.println("11. Add Department");
                System.out.println("12. View Departments");
                System.out.println("13. View Doctors in Department");
                System.out.println("14. Update Department Head");
                System.out.println("=== MEDICAL RECORDS ===");
                System.out.println("15. Add Medical Record");
                System.out.println("16. View Medical Records");
                System.out.println("17. View Detailed Medical Record");
                System.out.println("18. Update Medical Record");
                System.out.println("19. Search Medical Records");
                System.out.println("=== DISEASE MANAGEMENT ===");
                System.out.println("20. Add Disease");
                System.out.println("21. View Diseases");
                System.out.println("22. Search Diseases by Symptoms");
                System.out.println("23. View Disease Details");
                System.out.println("24. Update Disease");
                System.out.println("25. Match Symptoms");
                System.out.println("26. Delete Disease");
                System.out.println("=== PRESCRIPTION ===");
                System.out.println("27. Add Prescription");
                System.out.println("28. View Patient Prescriptions");
                System.out.println("29. View All Prescriptions");
                System.out.println("=== SENSOR DATA ===");
                System.out.println("30. Store Sensor Data");
                System.out.println("31. View Patient Sensor Data");
                System.out.println("32. View Recent Sensor Data");
                System.out.println("=== ADMIN ===");
                System.out.println("33. View System Overview");
                System.out.println("34. View System Logs");
                System.out.println("35. Exit");
                System.out.print("Enter your choice: ");

                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        patient.addPatient();
                        break;
                    case 2:
                        patient.viewPatients();
                        break;
                    case 3:
                        bookAppointment(patient, doctor, connection, scanner);
                        break;
                    case 4:
                        doctor.viewDoctors();
                        break;
                    case 5:
                        admin.addDoctor();
                        break;
                    case 6:
                        admin.reassignDoctor();
                        break;
                    case 7:
                        admin.removeDoctor();
                        break;
                    case 8:
                        pharmacy.addMedication();
                        break;
                    case 9:
                        pharmacy.viewMedications();
                        break;
                    case 10:
                        pharmacy.checkStock();
                        break;
                    case 11:
                        department.addDepartment();
                        break;
                    case 12:
                        department.viewDepartments();
                        break;
                    case 13:
                        department.viewDoctorsInDepartment();
                        break;
                    case 14:
                        department.updateDepartmentHead();
                        break;
                    case 15:
                        medicalRecord.addMedicalRecord();
                        break;
                    case 16:
                        medicalRecord.viewMedicalRecords();
                        break;
                    case 17:
                        medicalRecord.viewDetailedRecord();
                        break;
                    case 18:
                        medicalRecord.updateMedicalRecord();
                        break;
                    case 19:
                        medicalRecord.searchRecordsByPatientName();
                        break;
                    case 20:
                        disease.addDisease();
                        break;
                    case 21:
                        disease.viewDiseases();
                        break;
                    case 22:
                        disease.searchDiseasesBySymptoms();
                        break;
                    case 23:
                        disease.viewDiseaseDetails();
                        break;
                    case 24:
                        disease.updateDisease();
                        break;
                    case 25:
                        disease.matchSymptoms();
                        break;
                    case 26:
                        disease.deleteDisease();
                        break;
                    case 27:
                        prescription.addPrescription();
                        break;
                    case 28:
                        prescription.viewPatientPrescriptions();
                        break;
                    case 29:
                        prescription.viewAllPrescriptions();
                        break;
                    case 30:
                        sensorData.storeSensorData();
                        break;
                    case 31:
                        sensorData.viewPatientSensorData();
                        break;
                    case 32:
                        sensorData.viewRecentSensorData();
                        break;
                    case 33:
                        admin.viewAll();
                        break;
                    case 34:
                        admin.viewSystemLogs();
                        break;
                    case 35:
                        System.out.println("Exiting Healthcare System...");
                        return;
                    default:
                        System.out.println("Invalid choice! Try again.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Book appointment method
    public static void bookAppointment(Patient patient, Doctor doctor, Connection connection, Scanner scanner) {
        try {
            System.out.print("Enter patient ID: ");
            int patientId = scanner.nextInt();

            System.out.print("Enter doctor ID: ");
            int doctorId = scanner.nextInt();

            System.out.print("Enter appointment date (yyyy-mm-dd): ");
            String appointmentDate = scanner.next();

            if (patient.getPatientById(patientId) && doctor.getDoctorById(doctorId)) {
                if (checkDoctorAvailability(doctorId, appointmentDate, connection)) {
                    String query = "INSERT INTO appointment (patient_id, doctor_id, appointment_date) VALUES (?, ?, ?)";

                    PreparedStatement ps = connection.prepareStatement(query);
                    ps.setInt(1, patientId);
                    ps.setInt(2, doctorId);
                    ps.setString(3, appointmentDate);

                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        System.out.println("✅ Appointment booked successfully!");
                    } else {
                        System.out.println("❌ Failed to book appointment.");
                    }
                } else {
                    System.out.println("⚠️ Doctor is not available on this date.");
                }
            } else {
                System.out.println("❌ Invalid patient or doctor ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check if doctor is available on a given date
    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate, Connection connection) {
        String query = "SELECT COUNT(*) FROM appointment WHERE doctor_id = ? AND appointment_date = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, doctorId);
            ps.setString(2, appointmentDate);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return count == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}