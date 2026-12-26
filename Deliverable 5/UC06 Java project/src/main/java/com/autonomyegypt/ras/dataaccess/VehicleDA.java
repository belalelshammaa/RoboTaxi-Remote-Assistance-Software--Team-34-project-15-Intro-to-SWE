package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.Vehicle;
import com.autonomyegypt.ras.domain.VehicleStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class VehicleDA extends BaseDA {
    public VehicleDA(DatabaseConnection database) {
        super(database);
    }

    public Vehicle findVehicle(String vehicleId) {
        if (vehicleId == null || vehicleId.isBlank()) {
            return null;
        }
        String sql = "SELECT vehicleId, model, status, odometerKm, cameraFeeds "
                + "FROM Vehicle WHERE vehicleId = ?";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String feedsRaw = rs.getString("cameraFeeds");
                List<String> feeds = (feedsRaw == null || feedsRaw.isBlank())
                        ? Collections.emptyList()
                        : Arrays.asList(feedsRaw.split(";"));
                return new Vehicle(
                        rs.getString("vehicleId"),
                        rs.getString("model"),
                        VehicleStatus.valueOf(rs.getString("status")),
                        rs.getDouble("odometerKm"),
                        feeds
                );
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading Vehicle " + vehicleId, ex);
        }
    }
}
