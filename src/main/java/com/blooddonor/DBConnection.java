package com.blooddonor;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Helper class that provides a JDBC Connection to the MySQL database.
 * Update URL, USER, and PASSWORD below to match your local MySQL setup.
 */
public class DBConnection {

    // Database connection details (update PASSWORD with your local MySQL password)
    private static final String URL = "jdbc:mysql://localhost:3306/blood_donor_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Vns_radorino7";

    /**
     * Loads the MySQL JDBC driver and returns a new database Connection.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load the MySQL Connector/J driver class
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Check pom.xml dependencies.", e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
