package hotel.persistence;

import hotel.model.*;
import java.util.List;

public interface DataStore {

    List<Room> loadRooms();
    void saveRooms(List<Room> rooms);

    List<Guest> loadGuests();
    void saveGuests(List<Guest> guests);

    List<Booking> loadBookings();
    void saveBookings(List<Booking> bookings);

    List<Invoice> loadInvoices();
    void saveInvoices(List<Invoice> invoices);

    List<Cancellation> loadCancellations();
    void saveCancellations(List<Cancellation> cancellations);

    void seedSampleData();
}
