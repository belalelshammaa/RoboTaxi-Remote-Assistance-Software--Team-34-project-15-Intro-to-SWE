package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.Passenger;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PassengerDA extends BaseDA {
    public PassengerDA(DatabaseConnection database) {
        super(database);
    }

    public Passenger findPassenger(String passengerId) {
        if (passengerId == null || passengerId.isBlank()) {
            return null;
        }
        String sql = "SELECT passengerId, fullName, phone, preferredLanguage, accessibilityNeeds "
                + "FROM Passenger WHERE passengerId = ?";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, passengerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Passenger(
                        rs.getString("passengerId"),
                        rs.getString("fullName"),
                        rs.getString("phone"),
                        rs.getString("preferredLanguage"),
                        rs.getString("accessibilityNeeds")
                );
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading Passenger " + passengerId, ex);
        }
    }
}
