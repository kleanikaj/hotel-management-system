package hotel.model;

public abstract class Room {

    private String roomNumber;
    private boolean available;

 
    public Room() {
        this.available = true;
    }

    public Room(String roomNumber) {
        this.roomNumber = roomNumber;
        this.available = true;
    }

    public abstract double getPricePerNight();

    public abstract RoomType getRoomType();

    public abstract String getRoomDescription();


    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + getRoomType().getDisplayName()
             + ") — £" + String.format("%.2f", getPricePerNight()) + "/night";
    }
}
