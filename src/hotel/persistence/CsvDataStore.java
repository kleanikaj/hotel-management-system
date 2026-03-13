package hotel.persistence;

import hotel.model.*;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CsvDataStore implements DataStore {

    private static final String SEP = ",";
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Path dataDir;

    public CsvDataStore(String dataDirPath) {
        this.dataDir = Paths.get(dataDirPath);
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new RuntimeException(
                "Cannot create data directory: " + e.getMessage(), e);
        }
        // Seed on first run (rooms.csv absent)
        if (!Files.exists(dataDir.resolve("rooms.csv"))) {
            seedSampleData();
        }
    }

    //  ROOMS
    @Override
    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        Path file = dataDir.resolve("rooms.csv");
        if (!Files.exists(file)) return rooms;

        try (BufferedReader br = Files.newBufferedReader(file)) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(SEP, -1);
                String num     = p[0].trim();
                RoomType type  = RoomType.valueOf(p[1].trim());
                boolean avail  = Boolean.parseBoolean(p[2].trim());
                Room room = createRoom(type, num);
                room.setAvailable(avail);
                rooms.add(room);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading rooms: " + e.getMessage(), e);
        }
        return rooms;
    }

    @Override
    public void saveRooms(List<Room> rooms) {
        Path file = dataDir.resolve("rooms.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write("roomNumber,roomType,available");
            bw.newLine();
            for (Room r : rooms) {
                bw.write(r.getRoomNumber() + SEP
                       + r.getRoomType().name() + SEP
                       + r.isAvailable());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving rooms: " + e.getMessage(), e);
        }
    }

    /** Factory method — creates the correct Room subclass based on type. */
    private Room createRoom(RoomType type, String number) {
        switch (type) {
            case DELUXE: return new DeluxeRoom(number);
            case SUITE:  return new SuiteRoom(number);
            default:     return new StandardRoom(number);
        }
    }

    //  GUESTS
    @Override
    public List<Guest> loadGuests() {
        List<Guest> guests = new ArrayList<>();
        Path file = dataDir.resolve("guests.csv");
        if (!Files.exists(file)) return guests;

        try (BufferedReader br = Files.newBufferedReader(file)) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(SEP, -1);
                Guest g = new Guest();
                g.setId(p[0].trim());
                g.setFullName(p[1].trim());
                g.setPhone(p[2].trim());
                g.setEmail(p[3].trim());
                g.setCheckInDate(
                    p[4].trim().isEmpty() ? null
                        : LocalDate.parse(p[4].trim(), DATE_FMT));
                g.setCheckOutDate(
                    p[5].trim().isEmpty() ? null
                        : LocalDate.parse(p[5].trim(), DATE_FMT));
                guests.add(g);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading guests: " + e.getMessage(), e);
        }
        return guests;
    }

    @Override
    public void saveGuests(List<Guest> guests) {
        Path file = dataDir.resolve("guests.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write("id,fullName,phone,email,checkInDate,checkOutDate");
            bw.newLine();
            for (Guest g : guests) {
                bw.write(g.getId() + SEP
                       + g.getFullName() + SEP
                       + g.getPhone() + SEP
                       + g.getEmail() + SEP
                       + (g.getCheckInDate()  != null ? g.getCheckInDate().format(DATE_FMT) : "") + SEP
                       + (g.getCheckOutDate() != null ? g.getCheckOutDate().format(DATE_FMT) : ""));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving guests: " + e.getMessage(), e);
        }
    }

    //  BOOKINGS
    @Override
    public List<Booking> loadBookings() {
        List<Booking> bookings = new ArrayList<>();
        Path file = dataDir.resolve("bookings.csv");
        if (!Files.exists(file)) return bookings;

        try (BufferedReader br = Files.newBufferedReader(file)) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(SEP, -1);
                Booking b = new Booking();
                b.setBookingId(p[0].trim());
                b.setGuestId(p[1].trim());
                b.setRoomNumber(p[2].trim());
                b.setCheckIn(LocalDate.parse(p[3].trim(), DATE_FMT));
                b.setCheckOut(LocalDate.parse(p[4].trim(), DATE_FMT));
                b.setStatus(BookingStatus.valueOf(p[5].trim()));
                b.setNightlyRate(Double.parseDouble(p[6].trim()));
                bookings.add(b);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading bookings: " + e.getMessage(), e);
        }
        return bookings;
    }

    @Override
    public void saveBookings(List<Booking> bookings) {
        Path file = dataDir.resolve("bookings.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write("bookingId,guestId,roomNumber,checkIn,checkOut,status,nightlyRate");
            bw.newLine();
            for (Booking b : bookings) {
                bw.write(b.getBookingId() + SEP
                       + b.getGuestId() + SEP
                       + b.getRoomNumber() + SEP
                       + b.getCheckIn().format(DATE_FMT) + SEP
                       + b.getCheckOut().format(DATE_FMT) + SEP
                       + b.getStatus().name() + SEP
                       + b.getNightlyRate());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving bookings: " + e.getMessage(), e);
        }
    }

    //  INVOICES
    @Override
    public List<Invoice> loadInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        Path file = dataDir.resolve("invoices.csv");
        if (!Files.exists(file)) return invoices;

        try (BufferedReader br = Files.newBufferedReader(file)) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(SEP, -1);
                Invoice inv = new Invoice();
                inv.setInvoiceId(p[0].trim());
                inv.setBookingId(p[1].trim());
                inv.setGuestName(p[2].trim());
                inv.setRoomNumber(p[3].trim());
                inv.setRoomType(p[4].trim());
                inv.setCheckIn(LocalDate.parse(p[5].trim(), DATE_FMT));
                inv.setCheckOut(LocalDate.parse(p[6].trim(), DATE_FMT));
                inv.setNightlyRate(Double.parseDouble(p[7].trim()));
                inv.setNights(Integer.parseInt(p[8].trim()));
                inv.setSubtotal(Double.parseDouble(p[9].trim()));
                inv.setVat(Double.parseDouble(p[10].trim()));
                inv.setGrandTotal(Double.parseDouble(p[11].trim()));
                inv.setGeneratedAt(LocalDateTime.parse(p[12].trim(), DT_FMT));
                invoices.add(inv);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading invoices: " + e.getMessage(), e);
        }
        return invoices;
    }

    @Override
    public void saveInvoices(List<Invoice> invoices) {
        Path file = dataDir.resolve("invoices.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write("invoiceId,bookingId,guestName,roomNumber,roomType,"
                   + "checkIn,checkOut,nightlyRate,nights,subtotal,vat,grandTotal,generatedAt");
            bw.newLine();
            for (Invoice inv : invoices) {
                bw.write(inv.getInvoiceId() + SEP
                       + inv.getBookingId() + SEP
                       + inv.getGuestName() + SEP
                       + inv.getRoomNumber() + SEP
                       + inv.getRoomType() + SEP
                       + inv.getCheckIn().format(DATE_FMT) + SEP
                       + inv.getCheckOut().format(DATE_FMT) + SEP
                       + inv.getNightlyRate() + SEP
                       + inv.getNights() + SEP
                       + inv.getSubtotal() + SEP
                       + inv.getVat() + SEP
                       + inv.getGrandTotal() + SEP
                       + inv.getGeneratedAt().format(DT_FMT));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error saving invoices: " + e.getMessage(), e);
        }
    }

    //  CANCELLATIONS
    @Override
    public List<Cancellation> loadCancellations() {
        List<Cancellation> list = new ArrayList<>();
        Path file = dataDir.resolve("cancellations.csv");
        if (!Files.exists(file)) return list;

        try (BufferedReader br = Files.newBufferedReader(file)) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(SEP, -1);
                Cancellation c = new Cancellation();
                c.setCancellationId(p[0].trim());
                c.setBookingId(p[1].trim());
                c.setCancelledAt(LocalDateTime.parse(p[2].trim(), DT_FMT));
                c.setRefundAmount(Double.parseDouble(p[3].trim()));
                c.setRefundPercentage(Double.parseDouble(p[4].trim()));
                c.setReason(p.length > 5 ? p[5].trim() : "");
                list.add(c);
            }
        } catch (IOException e) {
            throw new RuntimeException(
                "Error loading cancellations: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void saveCancellations(List<Cancellation> cancellations) {
        Path file = dataDir.resolve("cancellations.csv");
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            bw.write("cancellationId,bookingId,cancelledAt,"
                   + "refundAmount,refundPercentage,reason");
            bw.newLine();
            for (Cancellation c : cancellations) {
                bw.write(c.getCancellationId() + SEP
                       + c.getBookingId() + SEP
                       + c.getCancelledAt().format(DT_FMT) + SEP
                       + c.getRefundAmount() + SEP
                       + c.getRefundPercentage() + SEP
                       + (c.getReason() != null ? c.getReason() : ""));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException(
                "Error saving cancellations: " + e.getMessage(), e);
        }
    }

    //  SEED DATA
    @Override
    public void seedSampleData() {
        //Rooms
        List<Room> rooms = new ArrayList<>();
        rooms.add(new StandardRoom("101"));
        rooms.add(new StandardRoom("102"));
        rooms.add(new StandardRoom("103"));
        rooms.add(new DeluxeRoom("201"));
        rooms.add(new DeluxeRoom("202"));
        rooms.add(new SuiteRoom("301"));
        saveRooms(rooms);

        //Guests
        List<Guest> guests = new ArrayList<>();
        guests.add(new Guest("G001", "Alice Johnson", "+44-7700-100001",
            "alice@email.com",
            LocalDate.of(2026, 2, 15), LocalDate.of(2026, 2, 18)));
        guests.add(new Guest("G002", "Bob Williams", "+44-7700-100002",
            "bob@email.com",
            LocalDate.of(2026, 2, 20), LocalDate.of(2026, 2, 23)));
        guests.add(new Guest("G003", "Carol Davis", "+44-7700-100003",
            "carol@email.com",
            LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 5)));
        saveGuests(guests);

        //Bookings
        List<Booking> bookings = new ArrayList<>();
        bookings.add(new Booking("B001", "G001", "101",
            LocalDate.of(2026, 2, 15), LocalDate.of(2026, 2, 18), 100.0));
        bookings.add(new Booking("B002", "G002", "201",
            LocalDate.of(2026, 2, 20), LocalDate.of(2026, 2, 23), 200.0));
        saveBookings(bookings);

        //Empty invoices & cancellations
        saveInvoices(new ArrayList<>());
        saveCancellations(new ArrayList<>());
    }
}
