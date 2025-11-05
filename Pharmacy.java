package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Pharmacy {
    private Connection connection;
    private Scanner scanner;

    public Pharmacy(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add new medication to pharmacy
    public void addMedication() {
        try {
            System.out.print("Enter Medication ID: ");
            String medicationId = scanner.next();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Medication Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Description: ");
            String description = scanner.nextLine();
            System.out.print("Enter Dosage: ");
            String dosage = scanner.next();
            System.out.print("Enter Quantity: ");
            int quantity = scanner.nextInt();
            System.out.print("Enter Price: ");
            double price = scanner.nextDouble();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Expiry Date (yyyy-mm-dd): ");
            String expiryDate = scanner.next();
            System.out.print("Enter Supplier: ");
            String supplier = scanner.next();

            String query = "INSERT INTO pharmacy (medication_id, name, description, dosage, quantity, price, expiry_date, supplier) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, medicationId);
            ps.setString(2, name);
            ps.setString(3, description);
            ps.setString(4, dosage);
            ps.setInt(5, quantity);
            ps.setDouble(6, price);
            ps.setString(7, expiryDate);
            ps.setString(8, supplier);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Medication added successfully!");
            } else {
                System.out.println("❌ Failed to add medication.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all medications
    public void viewMedications() {
        try {
            String query = "SELECT * FROM pharmacy";
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Medications List =====");
            System.out.println("+-----+--------------+------------------+-----------------+----------+----------+-------+--------------+--------------+");
            System.out.println("| ID  | Medication ID| Name             | Description     | Dosage   | Quantity | Price | Expiry Date | Supplier     |");
            System.out.println("+-----+--------------+------------------+-----------------+----------+----------+-------+--------------+--------------+");

            while (rs.next()) {
                int id = rs.getInt("id");
                String medicationId = rs.getString("medication_id");
                String name = rs.getString("name");
                String description = rs.getString("description");
                String dosage = rs.getString("dosage");
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");
                String expiryDate = rs.getString("expiry_date");
                String supplier = rs.getString("supplier");

                System.out.printf("| %-3d | %-12s | %-16s | %-15s | %-8s | %-8d | %-5.2f | %-12s | %-12s |\n",
                        id, medicationId, name, description, dosage, quantity, price, expiryDate, supplier);
            }
            System.out.println("+-----+--------------+------------------+-----------------+----------+----------+-------+--------------+--------------+");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check medication stock
    public void checkStock() {
        try {
            System.out.print("Enter Medication ID or Name to check stock: ");
            String searchTerm = scanner.next();
            
            String query = "SELECT * FROM pharmacy WHERE medication_id = ? OR name LIKE ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, searchTerm);
            ps.setString(2, "%" + searchTerm + "%");
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                System.out.println("\n===== Stock Information =====");
                System.out.println("Medication ID: " + rs.getString("medication_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Dosage: " + rs.getString("dosage"));
                System.out.println("Current Stock: " + rs.getInt("quantity"));
                System.out.println("Price: $" + rs.getDouble("price"));
                System.out.println("Expiry Date: " + rs.getString("expiry_date"));
                
                if (rs.getInt("quantity") < 10) {
                    System.out.println("⚠️  LOW STOCK! Please reorder soon.");
                }
            } else {
                System.out.println("❌ Medication not found!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
}
