package hotel.model;

public class SuiteRoom extends Room {

    private static final double PRICE_PER_NIGHT = 350.00;

    public SuiteRoom() {
        super();
    }

    public SuiteRoom(String roomNumber) {
        super(roomNumber);
    }

    @Override
    public double getPricePerNight() {
        return PRICE_PER_NIGHT;
    }

    @Override
    public RoomType getRoomType() {
        return RoomType.SUITE;
    }

    @Override
    public String getRoomDescription() {
        return "Luxury suite with separate living area, jacuzzi, panoramic view, and butler service.";
    }
}
