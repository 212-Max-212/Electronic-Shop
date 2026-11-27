package org.example.database;

public class DatabaseTest {
    public static void main(String[] args) {
        try (var connection = DatabaseConnection.getConnection()) {
            System.out.println("Database connected successfully!");
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
