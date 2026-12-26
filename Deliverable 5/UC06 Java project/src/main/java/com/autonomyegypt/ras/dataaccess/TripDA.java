package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.Passenger;
import com.autonomyegypt.ras.domain.Trip;
import com.autonomyegypt.ras.domain.TripStatus;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TripDA extends BaseDA {
    private final PassengerDA passengerDA;

    public TripDA(DatabaseConnection database) {
        super(database);
        this.passengerDA = new PassengerDA(database);
    }

    public Trip findTrip(String tripId) {
        if (tripId == null || tripId.isBlank()) {
            return null;
        }
        String sql = "SELECT tripId, passengerId, pickupLocation, dropoffLocation, startTime, endTime, "
                + "distanceKm, fareAmount, status, accessibleDropoffConfirmed, audioRecordingConsent, interruptionReason "
                + "FROM Trip WHERE tripId = ?";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Passenger passenger = passengerDA.findPassenger(rs.getString("passengerId"));
                Trip trip = new Trip(
                        rs.getString("tripId"),
                        rs.getString("pickupLocation"),
                        rs.getString("dropoffLocation"),
                        parseDateTime(rs.getString("startTime")),
                        parseDateTime(rs.getString("endTime")),
                        rs.getDouble("distanceKm"),
                        rs.getDouble("fareAmount"),
                        TripStatus.valueOf(rs.getString("status")),
                        rs.getInt("accessibleDropoffConfirmed") == 1,
                        rs.getInt("audioRecordingConsent") == 1,
                        passenger
                );
                trip.setInterruptionReason(rs.getString("interruptionReason"));
                return trip;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading Trip " + tripId, ex);
        }
    }

    public void updateTrip(Trip trip) {
        String sql = "UPDATE Trip SET dropoffLocation = ?, endTime = ?, status = ?, "
                + "accessibleDropoffConfirmed = ?, interruptionReason = ? WHERE tripId = ?";
        write(sql,
                trip.getDropoffLocation(),
                trip.getEndTime(),
                trip.getStatus(),
                trip.isAccessibleDropoffConfirmed(),
                trip.getInterruptionReason(),
                trip.getTripId());
    }
}
