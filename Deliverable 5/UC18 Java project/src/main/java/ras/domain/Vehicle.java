package ras.domain;

public class Vehicle {

    /** Average city speed used for the arrival estimate: 24 km/h = 400 metres per minute. */
    private static final double METRES_PER_MINUTE = 400;

    private final String vehicleId;
    private final String model;
    private VehicleStatus status;
    private final Double odometerKm;
    private final String currentCoordinates;
    private final Boolean isWheelchairAccessible;

    public Vehicle(String vehicleId, String model, VehicleStatus status, Double odometerKm,
                   String currentCoordinates, Boolean isWheelchairAccessible) {
        this.vehicleId = vehicleId;
        this.model = model;
        this.status = status;
        this.odometerKm = odometerKm;
        this.currentCoordinates = currentCoordinates;
        this.isWheelchairAccessible = isWheelchairAccessible;
    }

    /** A passenger who needs an accessible exit must also get an accessible car. */
    public Boolean isSuitableFor(Boolean accessibilityNeed) {
        return status == VehicleStatus.AVAILABLE && (!accessibilityNeed || isWheelchairAccessible);
    }

    /** Minutes needed to reach the given point, rounded up. */
    public Integer calculateEta(String locationCoords) {
        int metres = MapLocation.metresBetween(currentCoordinates, locationCoords);
        return Math.max(1, (int) Math.ceil(metres / METRES_PER_MINUTE));
    }

    public void dispatch() {
        if (status != VehicleStatus.AVAILABLE) throw new IllegalStateException("Vehicle " + vehicleId + " is not available.");
        status = VehicleStatus.DISPATCHED;
    }

    public String getVehicleId() { return vehicleId; }
    public String getModel() { return model; }
    public VehicleStatus getStatus() { return status; }
    public Double getOdometerKm() { return odometerKm; }
    public String getCurrentCoordinates() { return currentCoordinates; }
    public Boolean isWheelchairAccessible() { return isWheelchairAccessible; }
}
