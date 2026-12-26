package ras.dataaccess;

import ras.domain.IncidentSeverity;
import ras.domain.ReviewStatus;
import ras.domain.SafetyIncident;

public class SafetyIncidentDA extends BaseDA {

    public SafetyIncidentDA(DatabaseConnection database) { super(database); }

    /** The incident that the request was escalated to, or null. */
    public SafetyIncident findIncident(String requestId) {
        return queryOne("SELECT * FROM SafetyIncident WHERE requestId = ?",
                rs -> new SafetyIncident(rs.getString("incidentId"), IncidentSeverity.valueOf(rs.getString("severity")),
                        rs.getString("description"), time(rs, "occurredAt"), rs.getBoolean("emergencyServicesCalled"),
                        ReviewStatus.valueOf(rs.getString("reviewStatus")), rs.getString("reviewNotes")),
                requestId);
    }
}
