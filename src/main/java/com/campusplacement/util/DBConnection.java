package com.campusplacement.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/campus_placement"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=UTC";

    private static final String DB_USER =
            System.getenv("CAMPUS_DB_USER");

    private static final String DB_PASSWORD =
            System.getenv("CAMPUS_DB_PASSWORD");

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {

        if (DB_USER == null || DB_PASSWORD == null) {
            throw new SQLException(
                "Database credentials are not configured. "
                + "Please set CAMPUS_DB_USER and CAMPUS_DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(
                URL,
                DB_USER,
                DB_PASSWORD
        );
    }
}