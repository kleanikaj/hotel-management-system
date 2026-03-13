package hotel.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class DefaultRefundPolicy implements RefundPolicy {

    @Override
    public double calculateRefundPercentage(LocalDate checkInDate,
                                            LocalDateTime cancellationTime) {
        LocalDateTime checkInDateTime = checkInDate.atStartOfDay();
        long hoursUntilCheckIn = ChronoUnit.HOURS.between(cancellationTime,
                                                           checkInDateTime);

        if (hoursUntilCheckIn >= 48) {
            return 0.90;   
        } else if (hoursUntilCheckIn >= 24) {
            return 0.50;   
        } else {
            return 0.0;   
        }
    }

    @Override
    public String getPolicyDescription() {
        return "≥ 48 h before check-in → 90 % refund  |  "
             + "24–48 h → 50 % refund  |  "
             + "< 24 h → no refund";
    }
}
