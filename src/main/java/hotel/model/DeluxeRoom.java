package hotel.model;

// ============================================================
// WEEK 1 – INHERITANCE + POLYMORPHISM
// Deluxe rule: 10% discount if staying more than 3 nights
//              15% premium surcharge if sea view
// ============================================================
public class DeluxeRoom extends Room {

    private static final long serialVersionUID = 3L;
    private boolean hasSeaView;

    // WEEK 1 – CONSTRUCTOR OVERLOADING #1
    public DeluxeRoom(Integer roomNumber) {
        super(roomNumber, RoomType.DELUXE); // WEEK 1 – super
        this.hasSeaView = false;
    }

    // WEEK 1 – CONSTRUCTOR OVERLOADING #2
    public DeluxeRoom(Integer roomNumber, boolean hasSeaView) {
        super(roomNumber, RoomType.DELUXE,
              "Deluxe" + (hasSeaView ? " Sea View" : "") + " Room");
        this.hasSeaView = hasSeaView;
    }

    // WEEK 1 – POLYMORPHISM: different tariff logic from Standard and Suite
    @Override
    public double calculateTariff(int nights) {
        double base  = getBasePrice() * nights;         // WEEK 2 – unboxing
        double total = nights > 3 ? base * 0.90 : base; // 10% discount for long stays
        return hasSeaView ? total * 1.15 : total;        // 15% sea view surcharge
    }

    public boolean isHasSeaView() { return hasSeaView; }

    @Override
    public String toString() {
        return "[DELUXE" + (hasSeaView ? "-SEAVIEW" : "") + "] " + super.toString();
    }
}
