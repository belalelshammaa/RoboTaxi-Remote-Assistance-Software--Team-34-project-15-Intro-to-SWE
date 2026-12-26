package ras.domain;

import java.time.LocalDateTime;

public class Refund {

    private String refundId;
    private final Double amount;
    private final String reason;
    private final LocalDateTime issuedAt;
    private final RefundStatus status;

    /** The key is empty until RefundDA.saveRefund() assigns the next number. */
    public Refund(Double amount, String reason) {
        this.amount = amount;
        this.reason = reason;
        this.issuedAt = LocalDateTime.now().withNano(0);
        this.status = RefundStatus.ISSUED;
    }

    public String getRefundId() { return refundId; }
    public void setRefundId(String refundId) { this.refundId = refundId; }
    public Double getAmount() { return amount; }
    public String getReason() { return reason; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public RefundStatus getStatus() { return status; }
}
