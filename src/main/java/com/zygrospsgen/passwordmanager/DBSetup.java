package com.zygrospsgen.passwordmanager;

import java.sql.Connection;
import java.sql.Statement;

public class DBSetup {
    public static void createTables() {
        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                master_hash TEXT NOT NULL,
                salt TEXT NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
            """;

        String passwordsTable = """
            CREATE TABLE IF NOT EXISTS passwords (
                pass_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                site_name TEXT NOT NULL,
                site_username TEXT,
                password TEXT NOT NULL,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users (user_id)
            );
            """;

        try (Connection connect = DBConnection.connect();
             Statement stmt = connect.createStatement()) {
            stmt.execute(usersTable);
            stmt.execute(passwordsTable);
            System.out.println("Tables created.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
