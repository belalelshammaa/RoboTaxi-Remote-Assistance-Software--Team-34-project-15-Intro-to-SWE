package com.autonomyegypt.ras.dataaccess;

import com.autonomyegypt.ras.domain.Recording;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RecordingDA extends BaseDA {
    public RecordingDA(DatabaseConnection database) {
        super(database);
    }

    public String saveRecording(Recording recording, String requestId) {
        String recordingId = recording.getRecordingId();
        if (recordingId == null || recordingId.isBlank()) {
            recordingId = nextKey("Recording", "recordingId", "REC-", 5121);
            recording.setRecordingId(recordingId);
        }
        String sql = "INSERT INTO Recording "
                + "(recordingId, requestId, videoStreamUri, hasCabinAudio, visibleNoticeDisplayed, "
                + "createdAt, expiryDate, legalHold, legalHoldReason, isDeleted, stoppedAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        write(sql,
                recordingId,
                requestId,
                recording.getVideoStreamUri(),
                recording.isHasCabinAudio(),
                recording.isVisibleNoticeDisplayed(),
                recording.getCreatedAt(),
                recording.getExpiryDate(),
                recording.isLegalHold(),
                recording.getLegalHoldReason(),
                recording.isDeleted(),
                recording.getStoppedAt());
        return recordingId;
    }

    public Recording findRecording(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            return null;
        }
        String sql = "SELECT recordingId, videoStreamUri, hasCabinAudio, visibleNoticeDisplayed, "
                + "createdAt, expiryDate, legalHold, legalHoldReason, isDeleted, stoppedAt "
                + "FROM Recording WHERE requestId = ? ORDER BY createdAt DESC LIMIT 1";
        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            bind(ps, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Recording(
                        rs.getString("recordingId"),
                        rs.getString("videoStreamUri"),
                        rs.getInt("hasCabinAudio") == 1,
                        rs.getInt("visibleNoticeDisplayed") == 1,
                        parseDateTime(rs.getString("createdAt")),
                        parseDateTime(rs.getString("expiryDate")),
                        rs.getInt("legalHold") == 1,
                        rs.getString("legalHoldReason"),
                        rs.getInt("isDeleted") == 1,
                        parseDateTime(rs.getString("stoppedAt"))
                );
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Failed reading Recording for request " + requestId, ex);
        }
    }

    public void updateRecording(Recording recording) {
        String sql = "UPDATE Recording SET visibleNoticeDisplayed = ?, legalHold = ?, "
                + "legalHoldReason = ?, isDeleted = ?, stoppedAt = ? WHERE recordingId = ?";
        write(sql,
                recording.isVisibleNoticeDisplayed(),
                recording.isLegalHold(),
                recording.getLegalHoldReason(),
                recording.isDeleted(),
                recording.getStoppedAt(),
                recording.getRecordingId());
    }
}
