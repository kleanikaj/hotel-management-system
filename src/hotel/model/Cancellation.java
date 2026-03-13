package hotel.model;

import java.time.LocalDateTime;

public class Cancellation {

    private String cancellationId;
    private String bookingId;
    private LocalDateTime cancelledAt;
    private double refundAmount;
    private double refundPercentage; 
    private String reason;

    public Cancellation() {
    }

    public Cancellation(String cancellationId, String bookingId,
                        LocalDateTime cancelledAt, double refundAmount,
                        double refundPercentage, String reason) {
        this.cancellationId  = cancellationId;
        this.bookingId       = bookingId;
        this.cancelledAt     = cancelledAt;
        this.refundAmount    = refundAmount;
        this.refundPercentage = refundPercentage;
        this.reason          = reason;
    }

    public String getCancellationId()    { return cancellationId; }
    public String getBookingId()         { return bookingId; }
    public LocalDateTime getCancelledAt(){ return cancelledAt; }
    public double getRefundAmount()      { return refundAmount; }
    public double getRefundPercentage()  { return refundPercentage; }
    public String getReason()            { return reason; }

    public void setCancellationId(String cancellationId) { this.cancellationId = cancellationId; }
    public void setBookingId(String bookingId)           { this.bookingId = bookingId; }
    public void setCancelledAt(LocalDateTime cancelledAt){ this.cancelledAt = cancelledAt; }
    public void setRefundAmount(double refundAmount)     { this.refundAmount = refundAmount; }
    public void setRefundPercentage(double refundPercentage) { this.refundPercentage = refundPercentage; }
    public void setReason(String reason)                 { this.reason = reason; }
}
