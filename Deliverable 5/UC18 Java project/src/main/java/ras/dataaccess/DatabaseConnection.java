package ras.dataaccess;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens the SQLite file, creates the tables on the first run and runs transactions. */
public class DatabaseConnection implements AutoCloseable {

    private final Connection connection;

    public DatabaseConnection(Path file) {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            connection = DriverManager.getConnection("jdbc:sqlite:" + file);
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }
            if (isEmpty()) {
                runScript("/db/schema.sql");
                runScript("/db/seed.sql");
            }
        } catch (SQLException | IOException e) {
            throw new DataAccessException("The database file " + file + " could not be opened.", e);
        }
    }

    Connection getConnection() { return connection; }

    /** Everything inside the work is saved together. If one step fails, nothing is saved. */
    public void inTransaction(Runnable work) {
        try {
            connection.setAutoCommit(false);
            try {
                work.run();
                connection.commit();
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("The transaction could not be completed.", e);
        }
    }

    private boolean isEmpty() throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM sqlite_master WHERE type = 'table'")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private void runScript(String resource) throws SQLException, IOException {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(resource); Statement statement = connection.createStatement()) {
            for (String sql : new String(in.readAllBytes(), StandardCharsets.UTF_8).split(";")) {
                if (!sql.isBlank()) statement.executeUpdate(sql);
            }
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DataAccessException("The database could not be closed.", e);
        }
    }
}
