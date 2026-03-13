package hotel.service;

import hotel.model.*;
import hotel.persistence.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class RoomService {

    private List<Room> rooms;
    private final DataStore dataStore;

    public RoomService(DataStore dataStore) {
        this.dataStore = dataStore;
        this.rooms = dataStore.loadRooms();
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Room> getRoomsByType(RoomType type) {
        return rooms.stream()
                .filter(r -> r.getRoomType() == type)
                .collect(Collectors.toList());
    }

    public Room findByNumber(String roomNumber) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber().equals(roomNumber))
                .findFirst().orElse(null);
    }

    public void addRoom(Room room) {
        if (findByNumber(room.getRoomNumber()) != null) {
            throw new IllegalArgumentException(
                "Room " + room.getRoomNumber() + " already exists.");
        }
        rooms.add(room);
        save();
    }

    public void toggleAvailability(String roomNumber) {
        Room room = findByNumber(roomNumber);
        if (room != null) {
            room.setAvailable(!room.isAvailable());
            save();
        }
    }

    public long countTotal()     { return rooms.size(); }
    public long countAvailable() { return rooms.stream().filter(Room::isAvailable).count(); }
    public long countOccupied()  { return rooms.size() - countAvailable(); }

    public void save()   { dataStore.saveRooms(rooms); }
    public void reload() { this.rooms = dataStore.loadRooms(); }
}
