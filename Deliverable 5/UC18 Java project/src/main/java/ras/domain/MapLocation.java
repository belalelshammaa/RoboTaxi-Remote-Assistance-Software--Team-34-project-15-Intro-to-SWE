package ras.domain;

import java.time.LocalDateTime;

public class MapLocation {

    private static final double EARTH_RADIUS_METRES = 6_371_000;

    private final String locationId;
    private final String coordinates;
    private final Integer requestCountInWindow;
    private final Boolean isFlaggedForMapping;
    private final LocalDateTime lastFlaggedAt;
    private final String locationName;
    private final Boolean isSafeStopPoint;

    public MapLocation(String locationId, String coordinates, Integer requestCountInWindow, Boolean isFlaggedForMapping,
                       LocalDateTime lastFlaggedAt, String locationName, Boolean isSafeStopPoint) {
        this.locationId = locationId;
        this.coordinates = coordinates;
        this.requestCountInWindow = requestCountInWindow;
        this.isFlaggedForMapping = isFlaggedForMapping;
        this.lastFlaggedAt = lastFlaggedAt;
        this.locationName = locationName;
        this.isSafeStopPoint = isSafeStopPoint;
    }

    /** Straight-line distance in metres. */
    public Integer distanceTo(MapLocation point) {
        return metresBetween(coordinates, point.coordinates);
    }

    /** Coordinates are stored as "latitude,longitude". */
    static int metresBetween(String from, String to) {
        double[] a = parse(from), b = parse(to);
        double dLat = Math.toRadians(b[0] - a[0]), dLon = Math.toRadians(b[1] - a[1]);
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(a[0])) * Math.cos(Math.toRadians(b[0])) * Math.pow(Math.sin(dLon / 2), 2);
        return (int) Math.round(2 * EARTH_RADIUS_METRES * Math.asin(Math.sqrt(h)));
    }

    private static double[] parse(String text) {
        String[] parts = text.split(",");
        return new double[] { Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim()) };
    }

    public String getLocationId() { return locationId; }
    public String getCoordinates() { return coordinates; }
    public String getLocationName() { return locationName; }
    public Integer getRequestCountInWindow() { return requestCountInWindow; }
    public Boolean isFlaggedForMapping() { return isFlaggedForMapping; }
    public LocalDateTime getLastFlaggedAt() { return lastFlaggedAt; }
    public Boolean isSafeStopPoint() { return isSafeStopPoint; }
}
