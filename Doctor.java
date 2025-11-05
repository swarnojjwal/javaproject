package Healthcaresystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Doctor {
    private Connection connection;
    private Scanner scanner;

    public Doctor(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void viewDoctors() {
        String query = "select * from doctor";
        try {
            PreparedStatement preparedstatement = connection.prepareStatement(query);
            ResultSet resultset = preparedstatement.executeQuery();
            System.out.println("doctor :");
            System.out.println("+-----------+----------------------+----------------------+");
            System.out.println("| doctor_id | name                 | specialization       |");
            System.out.println("+-----------+----------------------+----------------------+");
            while (resultset.next()) {
                int id = resultset.getInt("id");
                String name = resultset.getString("name");
                String specialization = resultset.getString("specialization");
                System.out.printf("| %-9d | %-22s | %-22s |%n", id, name, specialization);
                System.out.println("+-----------+----------------------+----------------------+");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean getDoctorById(int id) {
        String query = "select * from doctor where id=?";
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
    

