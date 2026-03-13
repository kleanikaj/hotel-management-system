package hotel.model;

public class DeluxeRoom extends Room {

    private static final double PRICE_PER_NIGHT = 200.00;

    public DeluxeRoom() {
        super();
    }

    public DeluxeRoom(String roomNumber) {
        super(roomNumber);
    }

    @Override
    public double getPricePerNight() {
        return PRICE_PER_NIGHT;
    }

    @Override
    public RoomType getRoomType() {
        return RoomType.DELUXE;
    }

    @Override
    public String getRoomDescription() {
        return "Deluxe room with king bed, mini-bar, city view, and lounge area.";
    }
}
