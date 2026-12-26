package ras.dataaccess;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** JDBC code shared by the data access classes. Every statement is parameterised. */
abstract class BaseDA {

    interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    final DatabaseConnection database;

    BaseDA(DatabaseConnection database) { this.database = database; }

    <T> List<T> query(String sql, RowMapper<T> mapper, Object... values) {
        try (PreparedStatement statement = prepare(sql, values); ResultSet rs = statement.executeQuery()) {
            List<T> rows = new ArrayList<>();
            while (rs.next()) rows.add(mapper.map(rs));
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Reading from the database failed.", e);
        }
    }

    <T> T queryOne(String sql, RowMapper<T> mapper, Object... values) {
        List<T> rows = query(sql, mapper, values);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Runs an INSERT or UPDATE that must change exactly one row. */
    void write(String sql, Object... values) {
        try (PreparedStatement statement = prepare(sql, values)) {
            if (statement.executeUpdate() != 1) throw new SQLException("Expected one changed row.");
        } catch (SQLException e) {
            throw new DataAccessException("Writing to the database failed.", e);
        }
    }

    /** Next key of a table whose keys look like PREFIX-number. */
    String nextKey(String table, String column, String prefix) {
        Integer last = queryOne("SELECT COALESCE(MAX(CAST(SUBSTR(" + column + ", " + (prefix.length() + 1) + ") AS INTEGER)), 0) FROM " + table,
                rs -> rs.getInt(1));
        return prefix + (last + 1);
    }

    private PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement statement = database.getConnection().prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            Object value = values[i];
            if (value instanceof Boolean flag) value = flag ? 1 : 0;
            else if (value instanceof Enum<?> constant) value = constant.name();
            else if (value instanceof LocalDateTime time) value = time.toString();
            statement.setObject(i + 1, value);
        }
        return statement;
    }

    static LocalDateTime time(ResultSet rs, String column) throws SQLException {
        String text = rs.getString(column);
        return text == null ? null : LocalDateTime.parse(text);
    }

    static Integer integer(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
