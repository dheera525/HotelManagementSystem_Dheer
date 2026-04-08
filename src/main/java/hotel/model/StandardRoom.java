package hotel.model;

// ============================================================
// WEEK 1 – INHERITANCE: StandardRoom extends Room
// WEEK 1 – POLYMORPHISM: overrides calculateTariff() with its own logic
// ============================================================
public class StandardRoom extends Room {

    private static final long serialVersionUID = 2L;

    // WEEK 1 – super() calls the parent (Room) constructor
    public StandardRoom(Integer roomNumber) {
        super(roomNumber, RoomType.STANDARD);
    }

    public StandardRoom(Integer roomNumber, String description) {
        super(roomNumber, RoomType.STANDARD, description); // WEEK 1 – super with args
    }

    // WEEK 1 – POLYMORPHISM: @Override means this replaces Room's abstract method
    // Standard rule: simple base price × nights, no discounts
    @Override
    public double calculateTariff(int nights) {
        return getBasePrice() * nights; // WEEK 2 – getBasePrice() unboxes Double → double
    }

    @Override
    public String toString() {
        return "[STANDARD] " + super.toString(); // WEEK 1 – super.toString() calls Room's version
    }
}
