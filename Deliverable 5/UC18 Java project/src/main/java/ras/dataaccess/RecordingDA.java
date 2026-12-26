package ras.dataaccess;

import ras.domain.Recording;

public class RecordingDA extends BaseDA {

    public RecordingDA(DatabaseConnection database) { super(database); }

    /** The recording captured for the request, or null. */
    public Recording findRecording(String requestId) {
        return queryOne("SELECT * FROM Recording WHERE requestId = ? AND isDeleted = 0",
                rs -> new Recording(rs.getString("recordingId"), rs.getString("videoStreamUri"), rs.getBoolean("hasCabinAudio"),
                        rs.getBoolean("visibleNoticeDisplayed"), time(rs, "createdAt"), time(rs, "expiryDate"),
                        rs.getBoolean("legalHold"), rs.getString("legalHoldReason"), rs.getBoolean("isDeleted")),
                requestId);
    }

    public void updateRecording(Recording aRec) {
        write("UPDATE Recording SET legalHold = ?, legalHoldReason = ? WHERE recordingId = ?",
                aRec.isLegalHold(), aRec.getLegalHoldReason(), aRec.getRecordingId());
    }
}
