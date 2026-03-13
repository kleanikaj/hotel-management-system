package hotel.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Invoice implements Billable {

    public static final double VAT_RATE = 0.20;

    private String invoiceId;
    private String bookingId;
    private String guestName;
    private String roomNumber;
    private String roomType;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double nightlyRate;
    private int nights;
    private double subtotal;
    private double vat;
    private double grandTotal;
    private LocalDateTime generatedAt;

    public Invoice() {
    }

    public Invoice(String invoiceId, Booking booking,
                   String guestName, String roomType) {
        this.invoiceId   = invoiceId;
        this.bookingId   = booking.getBookingId();
        this.guestName   = guestName;
        this.roomNumber  = booking.getRoomNumber();
        this.roomType    = roomType;
        this.checkIn     = booking.getCheckIn();
        this.checkOut    = booking.getCheckOut();
        this.nightlyRate = booking.getNightlyRate();
        this.nights      = (int) booking.getNights();
        this.subtotal    = booking.calculateSubtotal();
        this.vat         = booking.calculateVAT();
        this.grandTotal  = booking.calculateGrandTotal();
        this.generatedAt = LocalDateTime.now();
    }


    @Override
    public double calculateSubtotal() {
        return subtotal;
    }

    @Override
    public double calculateVAT() {
        return vat;
    }

    @Override
    public double calculateGrandTotal() {
        return grandTotal;
    }

    @Override
    public String getBillSummary() {
        return String.format(
            "═══════════════════════════════════════\n"
          + "            HOTEL INVOICE\n"
          + "═══════════════════════════════════════\n"
          + "Invoice No  : %s\n"
          + "Booking Ref : %s\n"
          + "Date        : %s\n"
          + "───────────────────────────────────────\n"
          + "Guest       : %s\n"
          + "Room        : %s (%s)\n"
          + "Check-in    : %s\n"
          + "Check-out   : %s\n"
          + "───────────────────────────────────────\n"
          + "%d night(s) x £%.2f       £%.2f\n"
          + "VAT (20%%)                 £%.2f\n"
          + "───────────────────────────────────────\n"
          + "TOTAL                     £%.2f\n"
          + "═══════════════════════════════════════",
            invoiceId, bookingId,
            generatedAt != null ? generatedAt.toLocalDate() : "N/A",
            guestName, roomNumber, roomType,
            checkIn, checkOut,
            nights, nightlyRate, subtotal,
            vat, grandTotal);
    }

    public String getInvoiceId()       { return invoiceId; }
    public String getBookingId()       { return bookingId; }
    public String getGuestName()       { return guestName; }
    public String getRoomNumber()      { return roomNumber; }
    public String getRoomType()        { return roomType; }
    public LocalDate getCheckIn()      { return checkIn; }
    public LocalDate getCheckOut()     { return checkOut; }
    public double getNightlyRate()     { return nightlyRate; }
    public int getNights()             { return nights; }
    public double getSubtotal()        { return subtotal; }
    public double getVat()             { return vat; }
    public double getGrandTotal()      { return grandTotal; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }

    public void setInvoiceId(String invoiceId)       { this.invoiceId = invoiceId; }
    public void setBookingId(String bookingId)       { this.bookingId = bookingId; }
    public void setGuestName(String guestName)       { this.guestName = guestName; }
    public void setRoomNumber(String roomNumber)     { this.roomNumber = roomNumber; }
    public void setRoomType(String roomType)         { this.roomType = roomType; }
    public void setCheckIn(LocalDate checkIn)        { this.checkIn = checkIn; }
    public void setCheckOut(LocalDate checkOut)       { this.checkOut = checkOut; }
    public void setNightlyRate(double nightlyRate)   { this.nightlyRate = nightlyRate; }
    public void setNights(int nights)                { this.nights = nights; }
    public void setSubtotal(double subtotal)         { this.subtotal = subtotal; }
    public void setVat(double vat)                   { this.vat = vat; }
    public void setGrandTotal(double grandTotal)     { this.grandTotal = grandTotal; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
