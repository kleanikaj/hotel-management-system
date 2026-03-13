package hotel.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface RefundPolicy {

    double calculateRefundPercentage(LocalDate checkInDate,
                                     LocalDateTime cancellationTime);

    String getPolicyDescription();
}
