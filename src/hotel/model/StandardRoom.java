package hotel.model;

public class StandardRoom extends Room {

    private static final double PRICE_PER_NIGHT = 100.00;

    public StandardRoom() {
        super();
    }

    public StandardRoom(String roomNumber) {
        super(roomNumber);
    }

    @Override
    public double getPricePerNight() {
        return PRICE_PER_NIGHT;
    }

    @Override
    public RoomType getRoomType() {
        return RoomType.STANDARD;
    }

    @Override
    public String getRoomDescription() {
        return "Standard room with one double bed, Wi-Fi, and TV.";
    }
}
