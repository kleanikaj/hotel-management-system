package hotel.service;

import hotel.model.Guest;
import hotel.persistence.DataStore;

import java.util.ArrayList;
import java.util.List;

public class GuestService {

    private List<Guest> guests;
    private final DataStore dataStore;

    public GuestService(DataStore dataStore) {
        this.dataStore = dataStore;
        this.guests = dataStore.loadGuests();
    }

    public List<Guest> getAllGuests() {
        return new ArrayList<>(guests);
    }

    public Guest findById(String id) {
        return guests.stream()
                .filter(g -> g.getId().equals(id))
                .findFirst().orElse(null);
    }

    public String generateId() {
        int max = guests.stream()
                .map(g -> {
                    try { return Integer.parseInt(g.getId().substring(1)); }
                    catch (Exception e) { return 0; }
                })
                .max(Integer::compareTo)
                .orElse(0);
        return String.format("G%03d", max + 1);
    }

    public void addGuest(Guest guest) {
        if (findById(guest.getId()) != null) {
            throw new IllegalArgumentException(
                "Guest ID " + guest.getId() + " already exists.");
        }
        guests.add(guest);
        save();
    }

    public void updateGuest(Guest updated) {
        for (int i = 0; i < guests.size(); i++) {
            if (guests.get(i).getId().equals(updated.getId())) {
                guests.set(i, updated);
                save();
                return;
            }
        }
        throw new IllegalArgumentException("Guest not found: " + updated.getId());
    }

    public void deleteGuest(String id) {
        boolean removed = guests.removeIf(g -> g.getId().equals(id));
        if (!removed) {
            throw new IllegalArgumentException("Guest not found: " + id);
        }
        save();
    }

    public void save()   { dataStore.saveGuests(guests); }
    public void reload() { this.guests = dataStore.loadGuests(); }
}
