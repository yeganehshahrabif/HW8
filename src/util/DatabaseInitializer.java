package util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initialize(Connection connection) {
        try (Statement stmt = connection.createStatement()) {

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id SERIAL PRIMARY KEY,
                        username VARCHAR(50) UNIQUE NOT NULL,
                        password VARCHAR(50) NOT NULL
                    )
                    """);

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS bank_cards (
                        id SERIAL PRIMARY KEY,
                        card_number VARCHAR(16) UNIQUE NOT NULL,
                        cvv2 VARCHAR(3) NOT NULL,
                        exp_date DATE NOT NULL,
                        balance NUMERIC(15,2) NOT NULL,
                        bank_name VARCHAR(50) NOT NULL,
                        user_id INT REFERENCES users(id)
                    )
                    """);

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id SERIAL PRIMARY KEY,
                        amount NUMERIC(15,2) NOT NULL,
                        transfer_type VARCHAR(20) NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        sender_card_id INT REFERENCES bank_cards(id),
                        receiver_card_id INT REFERENCES bank_cards(id),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            throw new RuntimeException("Error initializing database", e);
        }
    }
}
