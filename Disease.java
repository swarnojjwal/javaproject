package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Disease {
     private Connection connection;
    private Scanner scanner;

    public Disease(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add new disease
    public void addDisease() {
        try {
            System.out.print("Enter Disease ID: ");
            String diseaseId = scanner.next();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Disease Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Symptoms (comma separated): ");
            String symptoms = scanner.nextLine();
            System.out.print("Enter Treatment Plan: ");
            String treatmentPlan = scanner.nextLine();

            String query = "INSERT INTO disease (disease_id, name, symptoms, treatment_plan) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, diseaseId);
            ps.setString(2, name);
            ps.setString(3, symptoms);
            ps.setString(4, treatmentPlan);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Disease added successfully!");
            } else {
                System.out.println("❌ Failed to add disease.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all diseases
    public void viewDiseases() {
        try {
            String query = "SELECT * FROM disease ORDER BY name";
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Diseases List =====");
            System.out.println("+-----+-------------+--------------------------------+--------------------------------+--------------------------------+");
            System.out.println("| ID  | Disease ID  | Name                           | Symptoms                       | Treatment Plan                 |");
            System.out.println("+-----+-------------+--------------------------------+--------------------------------+--------------------------------+");

            while (rs.next()) {
                int id = rs.getInt("id");
                String diseaseId = rs.getString("disease_id");
                String name = rs.getString("name");
                String symptoms = rs.getString("symptoms");
                String treatmentPlan = rs.getString("treatment_plan");

                // Truncate long strings for display
                String displayName = name.length() > 25 ? name.substring(0, 25) + "..." : name;
                String displaySymptoms = symptoms.length() > 25 ? symptoms.substring(0, 25) + "..." : symptoms;
                String displayTreatment = treatmentPlan.length() > 25 ? treatmentPlan.substring(0, 25) + "..." : treatmentPlan;

                System.out.printf("| %-3d | %-11s | %-30s | %-30s | %-30s |\n",
                        id, diseaseId, displayName, displaySymptoms, displayTreatment);
            }
            System.out.println("+-----+-------------+--------------------------------+--------------------------------+--------------------------------+");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Search diseases by symptoms
    public void searchDiseasesBySymptoms() {
        try {
            System.out.print("Enter symptom to search: ");
            String symptom = scanner.next();

            String query = "SELECT * FROM disease WHERE symptoms LIKE ? ORDER BY name";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, "%" + symptom + "%");
            
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Diseases with symptom: " + symptom + " =====");
            boolean found = false;
            
            while (rs.next()) {
                if (!found) {
                    System.out.println("+-----+-------------+--------------------------------+--------------------------------+");
                    System.out.println("| ID  | Disease ID  | Name                           | Treatment Plan                 |");
                    System.out.println("+-----+-------------+--------------------------------+--------------------------------+");
                    found = true;
                }
                
                int id = rs.getInt("id");
                String diseaseId = rs.getString("disease_id");
                String name = rs.getString("name");
                String treatmentPlan = rs.getString("treatment_plan");

                String displayName = name.length() > 25 ? name.substring(0, 25) + "..." : name;
                String displayTreatment = treatmentPlan.length() > 25 ? treatmentPlan.substring(0, 25) + "..." : treatmentPlan;

                System.out.printf("| %-3d | %-11s | %-30s | %-30s |\n",
                        id, diseaseId, displayName, displayTreatment);
            }
            
            if (found) {
                System.out.println("+-----+-------------+--------------------------------+--------------------------------+");
            } else {
                System.out.println("❌ No diseases found with this symptom.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View detailed disease information
    public void viewDiseaseDetails() {
        try {
            System.out.print("Enter Disease ID: ");
            String diseaseId = scanner.next();

            String query = "SELECT * FROM disease WHERE disease_id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, diseaseId);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n===== Disease Details =====");
                System.out.println("Disease ID: " + rs.getString("disease_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Symptoms: " + rs.getString("symptoms"));
                System.out.println("Treatment Plan: " + rs.getString("treatment_plan"));
                System.out.println("============================");
            } else {
                System.out.println("❌ Disease not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update disease information
    public void updateDisease() {
        try {
            System.out.print("Enter Disease ID to update: ");
            String diseaseId = scanner.next();
            scanner.nextLine(); // consume newline

            // Check if disease exists
            if (!checkDiseaseExists(diseaseId)) {
                System.out.println("❌ Disease not found!");
                return;
            }

            System.out.print("Enter New Disease Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter New Symptoms: ");
            String symptoms = scanner.nextLine();
            System.out.print("Enter New Treatment Plan: ");
            String treatmentPlan = scanner.nextLine();

            String query = "UPDATE disease SET name = ?, symptoms = ?, treatment_plan = ? WHERE disease_id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, symptoms);
            ps.setString(3, treatmentPlan);
            ps.setString(4, diseaseId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Disease updated successfully!");
            } else {
                System.out.println("❌ Failed to update disease.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Match symptoms to find possible diseases
    public void matchSymptoms() {
        try {
            System.out.print("Enter symptoms (comma separated): ");
            scanner.nextLine(); // consume newline
            String symptomsInput = scanner.nextLine();
            
            String[] symptoms = symptomsInput.split(",");
            
            System.out.println("\n===== Possible Diseases Based on Symptoms =====");
            boolean found = false;
            
            for (String symptom : symptoms) {
                String trimmedSymptom = symptom.trim();
                if (!trimmedSymptom.isEmpty()) {
                    String query = "SELECT * FROM disease WHERE symptoms LIKE ? ORDER BY name";
                    PreparedStatement ps = connection.prepareStatement(query);
                    ps.setString(1, "%" + trimmedSymptom + "%");
                    
                    ResultSet rs = ps.executeQuery();
                    
                    while (rs.next()) {
                        if (!found) {
                            System.out.println("+-------------+--------------------------------+--------------------------------+");
                            System.out.println("| Disease ID  | Name                           | Matching Symptom              |");
                            System.out.println("+-------------+--------------------------------+--------------------------------+");
                            found = true;
                        }
                        
                        String diseaseId = rs.getString("disease_id");
                        String name = rs.getString("name");
                        
                        System.out.printf("| %-11s | %-30s | %-30s |\n",
                                diseaseId, name, trimmedSymptom);
                    }
                }
            }
            
            if (found) {
                System.out.println("+-------------+--------------------------------+--------------------------------+");
            } else {
                System.out.println("❌ No diseases found matching these symptoms.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete disease
    public void deleteDisease() {
        try {
            System.out.print("Enter Disease ID to delete: ");
            String diseaseId = scanner.next();

            String query = "DELETE FROM disease WHERE disease_id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, diseaseId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Disease deleted successfully!");
            } else {
                System.out.println("❌ Disease not found or could not be deleted.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check if disease exists
    private boolean checkDiseaseExists(String diseaseId) {
        try {
            String query = "SELECT disease_id FROM disease WHERE disease_id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, diseaseId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
}
