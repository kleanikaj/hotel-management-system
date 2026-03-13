package hotel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking implements Billable {

    public static final double VAT_RATE = 0.20;

    private String bookingId;
    private String guestId;
    private String roomNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BookingStatus status;
    private double nightlyRate;

    public Booking() {
    }

    public Booking(String bookingId, String guestId, String roomNumber,
                   LocalDate checkIn, LocalDate checkOut, double nightlyRate) {
        this.bookingId  = bookingId;
        this.guestId    = guestId;
        this.roomNumber = roomNumber;
        this.checkIn    = checkIn;
        this.checkOut   = checkOut;
        this.nightlyRate = nightlyRate;
        this.status     = BookingStatus.CONFIRMED;
    }


    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    @Override
    public double calculateSubtotal() {
        return getNights() * nightlyRate;
    }

    @Override
    public double calculateVAT() {
        return calculateSubtotal() * VAT_RATE;
    }

    @Override
    public double calculateGrandTotal() {
        return calculateSubtotal() + calculateVAT();
    }

    @Override
    public String getBillSummary() {
        return String.format(
            "Booking %s: %d night(s) x £%.2f = £%.2f + VAT £%.2f = £%.2f",
            bookingId, getNights(), nightlyRate,
            calculateSubtotal(), calculateVAT(), calculateGrandTotal());
    }

    public String getBookingId()   { return bookingId; }
    public String getGuestId()     { return guestId; }
    public String getRoomNumber()  { return roomNumber; }
    public LocalDate getCheckIn()  { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public BookingStatus getStatus() { return status; }
    public double getNightlyRate() { return nightlyRate; }

    public void setBookingId(String bookingId)   { this.bookingId = bookingId; }
    public void setGuestId(String guestId)       { this.guestId = guestId; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public void setCheckIn(LocalDate checkIn)    { this.checkIn = checkIn; }
    public void setCheckOut(LocalDate checkOut)   { this.checkOut = checkOut; }
    public void setStatus(BookingStatus status)   { this.status = status; }
    public void setNightlyRate(double nightlyRate){ this.nightlyRate = nightlyRate; }

    @Override
    public String toString() {
        return bookingId + " | Room " + roomNumber + " | " + status.getDisplayName();
    }
}
