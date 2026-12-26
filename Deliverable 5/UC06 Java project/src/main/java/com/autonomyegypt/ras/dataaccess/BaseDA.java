package com.autonomyegypt.ras.dataaccess;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public abstract class BaseDA {
    protected final DatabaseConnection database;

    protected BaseDA(DatabaseConnection database) {
        this.database = database;
    }

    protected int write(String sql, Object... params) {
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Database write failed: " + sql, ex);
        }
    }

    protected void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object val = params[i];
            if (val instanceof Enum<?>) {
                ps.setString(i + 1, ((Enum<?>) val).name());
            } else if (val instanceof LocalDateTime) {
                ps.setString(i + 1, val.toString());
            } else if (val instanceof Boolean) {
                ps.setInt(i + 1, ((Boolean) val) ? 1 : 0);
            } else {
                ps.setObject(i + 1, val);
            }
        }
    }

    protected String nextKey(String table, String column, String prefix, int defaultStart) {
        String sql = "SELECT " + column + " FROM " + table;
        int maxNum = defaultStart - 1;
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                if (id != null && id.startsWith(prefix)) {
                    String tail = id.substring(prefix.length());
                    try {
                        int n = Integer.parseInt(tail);
                        if (n > maxNum) {
                            maxNum = n;
                        }
                    } catch (NumberFormatException ignored) {
                        // Ignore non-numeric suffix rows
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed generating next key for " + table + "." + column, ex);
        }
        return prefix + (maxNum + 1);
    }

    protected LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value);
    }
}
