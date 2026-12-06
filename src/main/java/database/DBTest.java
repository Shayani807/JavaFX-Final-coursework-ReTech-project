package com.retech.database;

import java.sql.Connection;

public class DBTest {

    public static void main(String[] args) {

        try {
            Connection connection = com.retech.database.DBConnection.getConnection();

            if (connection != null) {
                System.out.println("Database Connected Successfully!");
                System.out.println("Database: " +
                        connection.getCatalog());
            }

        } catch (Exception e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}