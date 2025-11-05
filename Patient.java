package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Patient{
    private Connection connection;
    private Scanner scanner;

    public Patient(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void addPatient() {
        System.out.print("enter patient name: ");
        String name = scanner.next();
        System.out.print("enter the patient age: ");
        int age = scanner.nextInt();
        System.out.print("enter patient gender: ");
        String gender = scanner.next();

        try {
            String query = "INSERT INTO patient(name, age, gender) VALUES(?,?,?)";
            PreparedStatement preparedstatement = connection.prepareStatement(query);
            preparedstatement.setString(1, name);
            preparedstatement.setInt(2, age);
            preparedstatement.setString(3, gender);
            int affectedrows = preparedstatement.executeUpdate();
            if (affectedrows > 0) {
                System.out.println("patient added successfully");
            } else {
                System.out.println("failed to add patient");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewPatients() {
        String query = "select * from patient";
        try {
            PreparedStatement preparedstatement = connection.prepareStatement(query);
            ResultSet resultset = preparedstatement.executeQuery();
            System.out.println("patient :");
            System.out.println("+-----------+----------------------+--------+-----------+");
            System.out.println("| patientid | name                 | age    | gender    |");
            System.out.println("+-----------+----------------------+--------+-----------+");
            while (resultset.next()) {
                int id = resultset.getInt("id");
                String name = resultset.getString("name");
                int age = resultset.getInt("age");
                String gender = resultset.getString("gender");
                System.out.printf("| %-9d | %-20s | %-6d | %-9s |%n", id, name, age, gender);
                System.out.println("+-----------+----------------------+--------+-----------+");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean getPatientById(int id) {
        String query = "select * from patient where id=?";
        try {
            PreparedStatement preparedstatement = connection.prepareStatement(query);
            preparedstatement.setInt(1, id);
            ResultSet resultset = preparedstatement.executeQuery();
            if (resultset.next()) {
                return true;
            } else {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
    

