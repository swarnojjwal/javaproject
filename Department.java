package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Department {
    
     private Connection connection;
    private Scanner scanner;

    public Department(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    // Add new department
    public void addDepartment() {
        try {
            System.out.print("Enter Department Agent ID: ");
            String agentId = scanner.next();
            scanner.nextLine(); // consume newline
            System.out.print("Enter Department Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Head Doctor ID: ");
            int headDoctorId = scanner.nextInt();

            String query = "INSERT INTO department (agent_id, name, head_doctor_id) VALUES (?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, agentId);
            ps.setString(2, name);
            ps.setInt(3, headDoctorId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Department added successfully!");
            } else {
                System.out.println("❌ Failed to add department.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View all departments
    public void viewDepartments() {
        try {
            String query = "SELECT d.*, dr.name as head_doctor_name " +
                          "FROM department d " +
                          "LEFT JOIN doctor dr ON d.head_doctor_id = dr.id";
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Departments List =====");
            System.out.println("+-----+------------+------------------+-----------------+----------------------+");
            System.out.println("| ID  | Agent ID   | Department Name  | Head Doctor ID  | Head Doctor Name     |");
            System.out.println("+-----+------------+------------------+-----------------+----------------------+");

            while (rs.next()) {
                int id = rs.getInt("id");
                String agentId = rs.getString("agent_id");
                String name = rs.getString("name");
                int headDoctorId = rs.getInt("head_doctor_id");
                String headDoctorName = rs.getString("head_doctor_name");

                System.out.printf("| %-3d | %-10s | %-16s | %-15d | %-20s |\n",
                        id, agentId, name, headDoctorId, headDoctorName != null ? headDoctorName : "Not Assigned");
            }
            System.out.println("+-----+------------+------------------+-----------------+----------------------+");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View doctors in a specific department
    public void viewDoctorsInDepartment() {
        try {
            System.out.print("Enter Department ID: ");
            int departmentId = scanner.nextInt();

            String query = "SELECT dr.* FROM doctor dr " +
                          "INNER JOIN department d ON dr.department_id = d.id " +
                          "WHERE d.id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, departmentId);
            
            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== Doctors in Department =====");
            System.out.println("+-----+------------+------------------+------------------+-----------------+");
            System.out.println("| ID  | Doctor ID  | Name             | Specialization   | Specialization Level |");
            System.out.println("+-----+------------+------------------+------------------+-----------------+");

            boolean hasDoctors = false;
            while (rs.next()) {
                hasDoctors = true;
                int id = rs.getInt("id");
                String doctorId = rs.getString("doctor_id");
                String name = rs.getString("name");
                String specialization = rs.getString("specialization");
                String specializationLevel = rs.getString("specialization_level");

                System.out.printf("| %-3d | %-10s | %-16s | %-16s | %-19s |\n",
                        id, doctorId, name, specialization, specializationLevel);
            }
            
            if (!hasDoctors) {
                System.out.println("| No doctors found in this department!                               |");
            }
            System.out.println("+-----+------------+------------------+------------------+-----------------+");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update department head
    public void updateDepartmentHead() {
        try {
            System.out.print("Enter Department ID: ");
            int departmentId = scanner.nextInt();
            System.out.print("Enter New Head Doctor ID: ");
            int headDoctorId = scanner.nextInt();

            String query = "UPDATE department SET head_doctor_id = ? WHERE id = ?";
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setInt(1, headDoctorId);
            ps.setInt(2, departmentId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Department head updated successfully!");
            } else {
                System.out.println("❌ Failed to update department head. Check if department exists.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
