package ras.dataaccess;

import ras.domain.Refund;

public class RefundDA extends BaseDA {

    public RefundDA(DatabaseConnection database) { super(database); }

    /** Inserts the refund of a trip and returns its key. */
    public String saveRefund(Refund aRef, String tripId) {
        String refundId = nextKey("Refund", "refundId", "REF-");
        write("INSERT INTO Refund (refundId, tripId, amount, reason, issuedAt, status) VALUES (?, ?, ?, ?, ?, ?)",
                refundId, tripId, aRef.getAmount(), aRef.getReason(), aRef.getIssuedAt(), aRef.getStatus());
        return refundId;
    }
}
