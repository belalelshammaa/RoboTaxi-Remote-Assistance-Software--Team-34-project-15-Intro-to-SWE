package ras.dataaccess;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import ras.domain.MapLocation;

public class MapLocationDA extends BaseDA {

    public MapLocationDA(DatabaseConnection database) { super(database); }

    public MapLocation findLocation(String locationId) {
        return queryOne("SELECT * FROM MapLocation WHERE locationId = ?", this::toLocation, locationId);
    }

    public List<MapLocation> findSafePoints() {
        return query("SELECT * FROM MapLocation WHERE isSafeStopPoint = 1", this::toLocation);
    }

    private MapLocation toLocation(ResultSet rs) throws SQLException {
        return new MapLocation(rs.getString("locationId"), rs.getString("coordinates"), rs.getInt("requestCountInWindow"),
                rs.getBoolean("isFlaggedForMapping"), time(rs, "lastFlaggedAt"), rs.getString("locationName"),
                rs.getBoolean("isSafeStopPoint"));
    }
}
