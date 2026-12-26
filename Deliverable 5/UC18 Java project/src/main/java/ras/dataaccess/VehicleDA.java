package ras.dataaccess;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import ras.domain.Vehicle;
import ras.domain.VehicleStatus;

public class VehicleDA extends BaseDA {

    public VehicleDA(DatabaseConnection database) { super(database); }

    public Vehicle findVehicle(String vehicleId) {
        return queryOne("SELECT * FROM Vehicle WHERE vehicleId = ?", this::toVehicle, vehicleId);
    }

    public List<Vehicle> findAvailableVehicles() {
        return query("SELECT * FROM Vehicle WHERE status = ? ORDER BY vehicleId", this::toVehicle, VehicleStatus.AVAILABLE);
    }

    public void updateVehicle(Vehicle aVeh) {
        write("UPDATE Vehicle SET status = ? WHERE vehicleId = ?", aVeh.getStatus(), aVeh.getVehicleId());
    }

    private Vehicle toVehicle(ResultSet rs) throws SQLException {
        return new Vehicle(rs.getString("vehicleId"), rs.getString("model"), VehicleStatus.valueOf(rs.getString("status")),
                rs.getDouble("odometerKm"), rs.getString("currentCoordinates"), rs.getBoolean("isWheelchairAccessible"));
    }
}
