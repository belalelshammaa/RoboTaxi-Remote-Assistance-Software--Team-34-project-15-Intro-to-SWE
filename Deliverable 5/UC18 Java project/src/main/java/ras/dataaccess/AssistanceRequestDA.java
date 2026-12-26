package ras.dataaccess;

import java.sql.ResultSet;
import java.sql.SQLException;
import ras.domain.AssistanceRequest;
import ras.domain.PriorityLevel;
import ras.domain.ProblemType;
import ras.domain.RequestStatus;

public class AssistanceRequestDA extends BaseDA {

    private final TripDA tripDA;
    private final MapLocationDA locationDA;

    public AssistanceRequestDA(DatabaseConnection database) {
        super(database);
        this.tripDA = new TripDA(database);
        this.locationDA = new MapLocationDA(database);
    }

    /** Loads the request together with its trip and location. */
    public AssistanceRequest findRequest(String requestId) {
        return queryOne("SELECT * FROM AssistanceRequest WHERE requestId = ?", this::toRequest, requestId);
    }

    private AssistanceRequest toRequest(ResultSet rs) throws SQLException {
        return new AssistanceRequest(rs.getString("requestId"), ProblemType.valueOf(rs.getString("problemType")),
                PriorityLevel.valueOf(rs.getString("priorityLevel")), rs.getDouble("confidenceScore"), time(rs, "raisedAt"),
                time(rs, "assignedAt"), time(rs, "resolvedAt"), RequestStatus.valueOf(rs.getString("status")),
                rs.getBoolean("isDangerousStop"), rs.getInt("videoDelayMs"), rs.getBoolean("pathDrawingBlocked"),
                tripDA.findTrip(rs.getString("tripId")), locationDA.findLocation(rs.getString("locationId")));
    }
}
