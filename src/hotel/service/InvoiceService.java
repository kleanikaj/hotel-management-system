package hotel.service;

import hotel.model.Booking;
import hotel.model.Invoice;
import hotel.persistence.DataStore;

import java.util.ArrayList;
import java.util.List;

public class InvoiceService {

    private List<Invoice> invoices;
    private final DataStore dataStore;

    public InvoiceService(DataStore dataStore) {
        this.dataStore = dataStore;
        this.invoices = dataStore.loadInvoices();
    }

    public List<Invoice> getAllInvoices() {
        return new ArrayList<>(invoices);
    }

    public Invoice findByBookingId(String bookingId) {
        return invoices.stream()
                .filter(inv -> inv.getBookingId().equals(bookingId))
                .findFirst().orElse(null);
    }

    public String generateId() {
        int max = invoices.stream()
                .map(inv -> {
                    try { return Integer.parseInt(inv.getInvoiceId().substring(3)); }
                    catch (Exception e) { return 0; }
                })
                .max(Integer::compareTo).orElse(0);
        return String.format("INV%03d", max + 1);
    }

    public Invoice generateInvoice(Booking booking,
                                   String guestName, String roomType) {
        if (findByBookingId(booking.getBookingId()) != null) {
            throw new IllegalArgumentException(
                "An invoice already exists for booking " + booking.getBookingId());
        }
        String id = generateId();
        Invoice invoice = new Invoice(id, booking, guestName, roomType);
        invoices.add(invoice);
        save();
        return invoice;
    }

    public void save()   { dataStore.saveInvoices(invoices); }
    public void reload() { this.invoices = dataStore.loadInvoices(); }
}
