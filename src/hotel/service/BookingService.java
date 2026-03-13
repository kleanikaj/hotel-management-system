package hotel.service;

import hotel.model.*;
import hotel.persistence.DataStore;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookingService {

    private List<Booking> bookings;
    private List<Cancellation> cancellations;
    private final DataStore dataStore;
    private final RoomService roomService;
    private RefundPolicy refundPolicy;

    public BookingService(DataStore dataStore, RoomService roomService) {
        this.dataStore   = dataStore;
        this.roomService = roomService;
        this.bookings     = dataStore.loadBookings();
        this.cancellations = dataStore.loadCancellations();
        this.refundPolicy = new DefaultRefundPolicy();
    }

    public void setRefundPolicy(RefundPolicy policy) {
        this.refundPolicy = policy;
    }

    public RefundPolicy getRefundPolicy() {
        return refundPolicy;
    }


    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public List<Booking> getConfirmedBookings() {
        return bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .collect(Collectors.toList());
    }

    public Booking findById(String id) {
        return bookings.stream()
                .filter(b -> b.getBookingId().equals(id))
                .findFirst().orElse(null);
    }

    public List<Cancellation> getAllCancellations() {
        return new ArrayList<>(cancellations);
    }


    public boolean isRoomAvailable(String roomNumber,
                                   LocalDate checkIn, LocalDate checkOut) {
        return bookings.stream()
                .filter(b -> b.getRoomNumber().equals(roomNumber))
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .noneMatch(b -> checkIn.isBefore(b.getCheckOut())
                             && checkOut.isAfter(b.getCheckIn()));
    }

    public List<Room> getAvailableRoomsForDates(LocalDate checkIn,
                                                 LocalDate checkOut) {
        return roomService.getAvailableRooms().stream()
                .filter(r -> isRoomAvailable(r.getRoomNumber(), checkIn, checkOut))
                .collect(Collectors.toList());
    }

    public String generateBookingId() {
        int max = bookings.stream()
                .map(b -> {
                    try { return Integer.parseInt(b.getBookingId().substring(1)); }
                    catch (Exception e) { return 0; }
                })
                .max(Integer::compareTo).orElse(0);
        return String.format("B%03d", max + 1);
    }

    public Booking createBooking(String guestId, String roomNumber,
                                 LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        Room room = roomService.findByNumber(roomNumber);
        if (room == null) {
            throw new IllegalArgumentException("Room " + roomNumber + " not found.");
        }
        if (!room.isAvailable()) {
            throw new IllegalArgumentException("Room " + roomNumber + " is out of service.");
        }
        if (!isRoomAvailable(roomNumber, checkIn, checkOut)) {
            throw new IllegalArgumentException(
                "Room " + roomNumber + " is already booked for the selected dates.");
        }

        double rate = room.getPricePerNight();
        String id = generateBookingId();
        Booking booking = new Booking(id, guestId, roomNumber,
                                      checkIn, checkOut, rate);
        bookings.add(booking);
        saveBookings();
        return booking;
    }

    private String generateCancellationId() {
        int max = cancellations.stream()
                .map(c -> {
                    try { return Integer.parseInt(c.getCancellationId().substring(1)); }
                    catch (Exception e) { return 0; }
                })
                .max(Integer::compareTo).orElse(0);
        return String.format("C%03d", max + 1);
    }

    public Cancellation cancelBooking(String bookingId, String reason) {
        Booking booking = findById(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException("Only confirmed bookings can be cancelled.");
        }

        LocalDateTime now = LocalDateTime.now();
        double pct = refundPolicy.calculateRefundPercentage(
                        booking.getCheckIn(), now);
        double refundAmount = booking.calculateGrandTotal() * pct;

        booking.setStatus(BookingStatus.CANCELLED);

        String cancelId = generateCancellationId();
        Cancellation cancellation = new Cancellation(
            cancelId, bookingId, now,
            Math.round(refundAmount * 100.0) / 100.0,
            pct * 100,
            reason);

        cancellations.add(cancellation);
        saveBookings();
        saveCancellations();
        return cancellation;
    }

    public List<Booking> getBookingsByStatus(BookingStatus status) {
        return bookings.stream()
                .filter(b -> b.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsForDateRange(LocalDate from, LocalDate to) {
        return bookings.stream()
                .filter(b -> !b.getCheckIn().isAfter(to) && !b.getCheckOut().isBefore(from))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByRoomType(RoomType type) {
        return bookings.stream()
                .filter(b -> {
                    Room r = roomService.findByNumber(b.getRoomNumber());
                    return r != null && r.getRoomType() == type;
                })
                .collect(Collectors.toList());
    }

    public long countUpcomingCheckIns() {
        LocalDate today = LocalDate.now();
        LocalDate weekOut = today.plusDays(7);
        return bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .filter(b -> !b.getCheckIn().isBefore(today)
                           && !b.getCheckIn().isAfter(weekOut))
                .count();
    }

    public void saveBookings()      { dataStore.saveBookings(bookings); }
    public void saveCancellations() { dataStore.saveCancellations(cancellations); }

    public void reload() {
        this.bookings     = dataStore.loadBookings();
        this.cancellations = dataStore.loadCancellations();
    }
}
