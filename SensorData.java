package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class SensorData {
    private Connection connection;
    private Scanner scanner;

    public SensorData(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Store sensor data
    public void storeSensorData() {
        try {
            System.out.print("Enter Sensor ID: ");
            String sensorId = scanner.next();
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Sensor Data Type (e.g., heart_rate, blood_pressure, temperature): ");
            String dataType = scanner.nextLine();
            System.out.print("Enter Sensor Value: ");
            String sensorValue = scanner.nextLine();
            System.out.print("Enter Additional Data (optional): ");
            String additionalData = scanner.nextLine();

            String query = "INSERT INTO sensor_data (sensor_id, patient_id, data_type, sensor_value, additional_data) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, sensorId);
            ps.setInt(2, patientId);
            ps.setString(3, dataType);
            ps.setString(4, sensorValue);
            ps.setString(5, additionalData);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Sensor data stored successfully!");
                
                // Check for critical values and alert if necessary
                checkCriticalValues(dataType, sensorValue, patientId);
            } else {
                System.out.println("❌ Failed to store sensor data.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View sensor data for a patient
    public void viewPatientSensorData() {
        try {
            System.out.print("Enter Patient ID: ");
            int patientId = scanner.nextInt();

            String query = "SELECT sd.*, p.name as patient_name " +
                          "FROM sensor_data sd " +
                          "JOIN patient p ON sd.patient_id = p.id " +
                          "WHERE sd.patient_id = ? " +
                          "ORDER BY sd.timestamp DESC";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, patientId);
            
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Patient Sensor Data =====");
            boolean hasData = false;
            
            while (rs.next()) {
                if (!hasData) {
                    System.out.println("Patient: " + rs.getString("patient_name"));
                    System.out.println("+-----+-------------+---------------------+------------------+----------------+------------------+");
                    System.out.println("| ID  | Sensor ID   | Timestamp           | Data Type        | Value          | Additional Data  |");
                    System.out.println("+-----+-------------+---------------------+------------------+----------------+------------------+");
                    hasData = true;
                }
                
                int id = rs.getInt("id");
                String sensorId = rs.getString("sensor_id");
                String timestamp = rs.getString("timestamp");
                String dataType = rs.getString("data_type");
                String sensorValue = rs.getString("sensor_value");
                String additionalData = rs.getString("additional_data");

                String displayDataType = dataType.length() > 15 ? dataType.substring(0, 15) + "..." : dataType;
                String displayValue = sensorValue.length() > 12 ? sensorValue.substring(0, 12) + "..." : sensorValue;
                String displayAdditional = additionalData != null && additionalData.length() > 15 ? 
                                         additionalData.substring(0, 15) + "..." : additionalData;

                System.out.printf("| %-3d | %-11s | %-19s | %-16s | %-14s | %-16s |\n",
                        id, sensorId, timestamp, displayDataType, displayValue, 
                        displayAdditional != null ? displayAdditional : "N/A");
            }
            
            if (hasData) {
                System.out.println("+-----+-------------+---------------------+------------------+----------------+------------------+");
            } else {
                System.out.println("❌ No sensor data found for this patient.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View recent sensor data
    public void viewRecentSensorData() {
        try {
            String query = "SELECT sd.*, p.name as patient_name " +
                          "FROM sensor_data sd " +
                          "JOIN patient p ON sd.patient_id = p.id " +
                          "ORDER BY sd.timestamp DESC LIMIT 20";
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Recent Sensor Data =====");
            System.out.println("+-----+-------------+---------------------+------------------+----------------+------------------+");
            System.out.println("| ID  | Sensor ID   | Timestamp           | Patient          | Data Type      | Value           |");
            System.out.println("+-----+-------------+---------------------+------------------+----------------+------------------+");

            while (rs.next()) {
                int id = rs.getInt("id");
                String sensorId = rs.getString("sensor_id");
                String timestamp = rs.getString("timestamp");
                String patientName = rs.getString("patient_name");
                String dataType = rs.getString("data_type");
                String sensorValue = rs.getString("sensor_value");

                String displayPatient = patientName.length() > 15 ? patientName.substring(0, 15) + "..." : patientName;
                String displayDataType = dataType.length() > 15 ? dataType.substring(0, 15) + "..." : dataType;
                String displayValue = sensorValue.length() > 12 ? sensorValue.substring(0, 12) + "..." : sensorValue;

                System.out.printf("| %-3d | %-11s | %-19s | %-16s | %-16s | %-16s |\n",
                        id, sensorId, timestamp, displayPatient, displayDataType, displayValue);
            }
            System.out.println("+-----+-------------+---------------------+------------------+----------------+------------------+");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check for critical sensor values
    private void checkCriticalValues(String dataType, String value, int patientId) {
        try {
            double numericValue = Double.parseDouble(value);
            boolean isCritical = false;
            String alertMessage = "";

            switch (dataType.toLowerCase()) {
                case "heart_rate":
                    if (numericValue < 60 || numericValue > 100) {
                        isCritical = true;
                        alertMessage = "Critical heart rate: " + value + " bpm";
                    }
                    break;
                case "blood_pressure":
                    // Assuming format "120/80"
                    String[] bp = value.split("/");
                    if (bp.length == 2) {
                        double systolic = Double.parseDouble(bp[0]);
                        double diastolic = Double.parseDouble(bp[1]);
                        if (systolic > 140 || diastolic > 90) {
                            isCritical = true;
                            alertMessage = "High blood pressure: " + value;
                        }
                    }
                    break;
                case "temperature":
                    if (numericValue > 38.0) {
                        isCritical = true;
                        alertMessage = "High temperature: " + value + "°C";
                    }
                    break;
            }

            if (isCritical) {
                System.out.println("🚨 ALERT: " + alertMessage + " for Patient ID: " + patientId);
                
                // Store alert in database if alerts table exists
                storeAlert(patientId, alertMessage);
            }
        } catch (NumberFormatException e) {
            // Non-numeric value, skip critical check
        }
    }

    // Store alert in database
    private void storeAlert(int patientId, String alertMessage) {
        try {
            String query = "INSERT INTO alerts (patient_id, alert_message, alert_level) VALUES (?, ?, 'HIGH')";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, patientId);
            ps.setString(2, alertMessage);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Alerts table might not exist, ignore
        }
    }
    
}
