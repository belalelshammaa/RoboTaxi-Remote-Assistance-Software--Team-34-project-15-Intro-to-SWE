package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.AuthorizedOperator;
import com.autonomyegypt.ras.domain.AvailabilityStatus;
import com.autonomyegypt.ras.domain.OperatorStatus;
import com.autonomyegypt.ras.domain.RemoteAssistant;
import com.autonomyegypt.ras.domain.ShiftSupervisor;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthorizedOperatorDA extends BaseDA {
    public AuthorizedOperatorDA(DatabaseConnection database) {
        super(database);
    }

    public AuthorizedOperator findOperator(String operatorId) {
        if (operatorId == null || operatorId.isBlank()) {
            return null;
        }
        String sql = "SELECT operatorId, fullName, email, role, status, availabilityStatus, "
                + "hourlyInterventionCount, continuousWorkMinutes, supervisionZone, escalationLevel "
                + "FROM AuthorizedOperator WHERE operatorId = ?";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, operatorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String role = rs.getString("role");
                OperatorStatus opStatus = OperatorStatus.valueOf(rs.getString("status"));
                if ("REMOTE_ASSISTANT".equals(role)) {
                    String avail = rs.getString("availabilityStatus");
                    AvailabilityStatus availStatus = (avail == null || avail.isBlank())
                            ? AvailabilityStatus.AVAILABLE
                            : AvailabilityStatus.valueOf(avail);
                    return new RemoteAssistant(
                            rs.getString("operatorId"),
                            rs.getString("fullName"),
                            rs.getString("email"),
                            opStatus,
                            availStatus,
                            rs.getInt("hourlyInterventionCount"),
                            rs.getInt("continuousWorkMinutes")
                    );
                } else {
                    return new ShiftSupervisor(
                            rs.getString("operatorId"),
                            rs.getString("fullName"),
                            rs.getString("email"),
                            opStatus,
                            rs.getString("supervisionZone"),
                            rs.getInt("escalationLevel")
                    );
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading AuthorizedOperator " + operatorId, ex);
        }
    }

    public void updateAssistant(RemoteAssistant assistant) {
        String sql = "UPDATE AuthorizedOperator SET status = ?, availabilityStatus = ?, "
                + "hourlyInterventionCount = ?, continuousWorkMinutes = ? WHERE operatorId = ?";
        write(sql,
                assistant.getStatus(),
                assistant.getAvailabilityStatus(),
                assistant.getHourlyInterventionCount(),
                assistant.getContinuousWorkMinutes(),
                assistant.getOperatorId());
    }
}
