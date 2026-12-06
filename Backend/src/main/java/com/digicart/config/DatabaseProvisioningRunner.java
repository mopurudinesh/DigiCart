package com.digicart.config;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.DriverManager;
import java.util.HexFormat;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Profile("database-provisioning")
public class DatabaseProvisioningRunner implements CommandLineRunner {

    private static final String APP_USER = "digicart_app";
    private static final String MIGRATOR_USER = "digicart_migrator";
    private static final String DATABASE = "digicart_db";
    private final JdbcTemplate jdbcTemplate;

    public DatabaseProvisioningRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        Path secretsFile = Path.of(".env.local.properties").toAbsolutePath().normalize();
        if (Files.exists(secretsFile)) {
            throw new IllegalStateException("Refusing to overwrite existing local database credentials at " + secretsFile);
        }

        Integer existingUsers = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mysql.user WHERE user IN (?, ?) AND host = 'localhost'",
                Integer.class,
                APP_USER,
                MIGRATOR_USER);
        if (existingUsers == null || existingUsers != 0) {
            throw new IllegalStateException("A DigiCart database account already exists; refusing to replace it.");
        }

        String appPassword = newPassword();
        String migratorPassword = newPassword();
        String credentials = String.join("\n", List.of(
                "# Local-only credentials generated for DigiCart. Do not commit this file.",
                "DB_HOST=localhost",
                "DB_PORT=3306",
                "DB_NAME=digicart_db",
                "DB_USERNAME=digicart_app",
                "DB_PASSWORD=" + appPassword,
                "DB_MIGRATOR_USERNAME=digicart_migrator",
                "DB_MIGRATOR_PASSWORD=" + migratorPassword,
                ""));
        Files.writeString(secretsFile, credentials, StandardCharsets.UTF_8);

        try (var connection = jdbcTemplate.getDataSource().getConnection();
                var statement = connection.createStatement()) {
            statement.execute("CREATE USER '" + APP_USER + "'@'localhost' IDENTIFIED BY '" + appPassword + "'");
            statement.execute("CREATE USER '" + MIGRATOR_USER + "'@'localhost' IDENTIFIED BY '" + migratorPassword + "'");
            statement.execute("GRANT SELECT, INSERT, UPDATE, DELETE ON `" + DATABASE + "`.* TO '" + APP_USER + "'@'localhost'");
            statement.execute("GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON `"
                    + DATABASE + "`.* TO '" + MIGRATOR_USER + "'@'localhost'");

            System.out.println("Verified grants for digicart_app:");
            printGrants(statement, APP_USER);
            System.out.println("Verified grants for digicart_migrator:");
            printGrants(statement, MIGRATOR_USER);
        }

        String jdbcUrl = "jdbc:mysql://localhost:3306/" + DATABASE + "?serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
        verifyReadConnection(jdbcUrl, APP_USER, appPassword);
        verifyReadConnection(jdbcUrl, MIGRATOR_USER, migratorPassword);

        System.out.println("Created digicart_app and digicart_migrator with database-scoped least-privilege grants.");
        System.out.println("Local credentials saved to Backend/.env.local.properties (ignored by Git).");
    }

    private void printGrants(java.sql.Statement statement, String username) throws Exception {
        try (var rows = statement.executeQuery("SHOW GRANTS FOR '" + username + "'@'localhost'")) {
            while (rows.next()) {
                System.out.println(rows.getString(1));
            }
        }
    }

    private void verifyReadConnection(String jdbcUrl, String username, String password) throws Exception {
        try (var connection = DriverManager.getConnection(jdbcUrl, username, password);
                var statement = connection.createStatement();
                var result = statement.executeQuery("SELECT 1")) {
            if (!result.next() || result.getInt(1) != 1) {
                throw new IllegalStateException("Database connectivity check failed for " + username);
            }
        }
        System.out.println("Verified local database connectivity for " + username + ".");
    }

    private String newPassword() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
