package hotel.model;

import java.time.LocalDate;

public class Guest extends Person {

    private LocalDate checkInDate;
    private LocalDate checkOutDate;

    public Guest() {
    }

    public Guest(String id, String fullName, String phone, String email,
                 LocalDate checkInDate, LocalDate checkOutDate) {
        super(id, fullName, phone, email);
        this.checkInDate = checkInDate;
        setCheckOutDate(checkOutDate);
    }

    @Override
    public String getRole() {
        return "Guest";
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        if (checkOutDate != null && checkInDate != null
                && !checkOutDate.isAfter(checkInDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        this.checkOutDate = checkOutDate;
    }
}
