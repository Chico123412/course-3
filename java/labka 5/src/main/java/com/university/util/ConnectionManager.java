package com.university.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class ConnectionManager {

    private static Connection connection;

    private ConnectionManager() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {

                Properties props = new Properties();
                try (InputStream is = ConnectionManager.class
                        .getClassLoader()
                        .getResourceAsStream("db.properties")) {
                    if (is == null) {
                        throw new RuntimeException("Файл db.properties не знайдено у classpath!");
                    }
                    props.load(is);
                } catch (IOException e) {
                    throw new RuntimeException("Помилка читання db.properties", e);
                }

                String url      = props.getProperty("db.url");
                String username = props.getProperty("db.username");
                String password = props.getProperty("db.password");


                Class.forName(props.getProperty("db.driver"));

                connection = DriverManager.getConnection(url, username, password);
                System.out.println(" Підключення до БД встановлено.");

            } catch (ClassNotFoundException e) {
                throw new RuntimeException("MySQL JDBC Driver не знайдено", e);
            } catch (SQLException e) {
                throw new RuntimeException("Не вдалося підключитися до БД: " + e.getMessage(), e);
            }
        }
        return connection;
    }

    public static void close() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println(" З'єднання з БД закрито.");
            } catch (SQLException e) {
                System.err.println("Помилка закриття з'єднання: " + e.getMessage());
            }
        }
    }
}
