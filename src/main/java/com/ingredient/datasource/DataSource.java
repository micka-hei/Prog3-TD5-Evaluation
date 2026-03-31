package com.ingredient.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {

    public Connection getConnection() {
        try {
            String jdbcUrl = System.getenv("JDBC_URL") != null ?
                    System.getenv("JDBC_URL") : "jdbc:postgresql://localhost:5432/mini_dish_db";
            String user = System.getenv("USER") != null ?
                    System.getenv("USER") : "postgres";
            String password = System.getenv("PASSWORD") != null ?
                    System.getenv("PASSWORD") : "postgres123";

            return DriverManager.getConnection(jdbcUrl, user, password);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to close connection", e);
            }
        }
    }
}