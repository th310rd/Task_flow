package com.example.demo;

import java.sql.*;

public class DatabaseManager {
    //For connect Database
    private static final String DATABASE_URL = "jdbc:postgresql://localhost:5432/task_db";
    private static final String USERNAME = "user";
    private static final String PASSWORD = "password";

    // Method to create the database schema
    public static void createDatabase() {
        try (Connection conn = DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // Create Task table
            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,"
                    + "username TEXT NOT NULL,"
                    + "password TEXT NOT NULL"
                    + ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS tasks ("
                    + "id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,"
                    + "title TEXT NOT NULL,"
                    + "description TEXT,"
                    + "completed BOOLEAN DEFAULT FALSE,"
                    + "due_date DATE,"
                    + "priority TEXT,"
                    + "assigned_user TEXT"
                    + ")");

        } catch (SQLException e) {
            System.out.println("Error creating database: " + e.getMessage());
        }
    }
    //For make connection between application and database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);
    }
    //Method for insert user to table
    public static void insertUser(String username, String password) {
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement("INSERT INTO Users(username, password) VALUES (?, ?)")) {
        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Error inserting user into database: " + e.getMessage());
    }
}
    //Method for checking is user exists
    public static boolean checkUserDetails(String username, String password) {
    try (Connection conn = getConnection();
         PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Users WHERE username = ? AND password = ?")) {
        stmt.setString(1, username);
        stmt.setString(2, password);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    } catch (SQLException e) {
        System.out.println("Error checking user details: " + e.getMessage());
        return false;
    }
}

}
