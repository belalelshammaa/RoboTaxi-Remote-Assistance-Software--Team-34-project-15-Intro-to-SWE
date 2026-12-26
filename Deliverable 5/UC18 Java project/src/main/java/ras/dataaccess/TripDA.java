package ras.dataaccess;

import java.sql.ResultSet;
import java.sql.SQLException;
import ras.domain.Trip;
import ras.domain.TripStatus;

public class TripDA extends BaseDA {

    private final PassengerDA passengerDA;
    private final VehicleDA vehicleDA;

    public TripDA(DatabaseConnection database) {
        super(database);
        this.passengerDA = new PassengerDA(database);
        this.vehicleDA = new VehicleDA(database);
    }

    /** Loads the trip together with its passenger and vehicle. */
    public Trip findTrip(String tripId) {
        return queryOne("SELECT * FROM Trip WHERE tripId = ?", this::toTrip, tripId);
    }

    /** Inserts a new trip and returns its key. */
    public String saveTrip(Trip aTrip) {
        String tripId = nextKey("Trip", "tripId", "TRP-");
        write("INSERT INTO Trip (tripId, passengerId, vehicleId, pickupLocation, dropoffLocation, distanceKm, fareAmount, status, "
                        + "accessibleDropoffConfirmed, audioRecordingConsent) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                tripId, aTrip.getPassenger().getPassengerId(), aTrip.getVehicle().getVehicleId(), aTrip.getPickupLocation(),
                aTrip.getDropoffLocation(), aTrip.getDistanceKm(), aTrip.getFareAmount(), aTrip.getStatus(),
                aTrip.isAccessibleDropoffConfirmed(), aTrip.hasAudioRecordingConsent());
        return tripId;
    }

    /** Saves the values that change when a trip is interrupted. */
    public void updateTrip(Trip aTrip) {
        write("UPDATE Trip SET endTime = ?, fareAmount = ?, status = ?, accessibleDropoffConfirmed = ?, interruptionReason = ?, "
                        + "earlyDropoffLocation = ?, replacementEtaMinutes = ?, cxEscalationId = ?, replacementTripId = ? WHERE tripId = ?",
                aTrip.getEndTime(), aTrip.getFareAmount(), aTrip.getStatus(), aTrip.isAccessibleDropoffConfirmed(),
                aTrip.getInterruptionReason(), aTrip.getEarlyDropoffLocation(), aTrip.getReplacementEtaMinutes(), aTrip.getCxEscalationId(),
                aTrip.getReplacementTrip() == null ? null : aTrip.getReplacementTrip().getTripId(), aTrip.getTripId());
    }

    private Trip toTrip(ResultSet rs) throws SQLException {
        return new Trip(rs.getString("tripId"), rs.getString("pickupLocation"), rs.getString("dropoffLocation"), time(rs, "startTime"),
                time(rs, "endTime"), rs.getDouble("distanceKm"), rs.getDouble("fareAmount"), TripStatus.valueOf(rs.getString("status")),
                rs.getBoolean("accessibleDropoffConfirmed"), rs.getBoolean("audioRecordingConsent"), rs.getString("interruptionReason"),
                rs.getString("earlyDropoffLocation"), integer(rs, "replacementEtaMinutes"), rs.getString("cxEscalationId"),
                passengerDA.findPassenger(rs.getString("passengerId")), vehicleDA.findVehicle(rs.getString("vehicleId")));
    }
}
