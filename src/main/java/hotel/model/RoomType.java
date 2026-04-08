package hotel.model;

// ============================================================
// WEEK 2 – ENUM with constructor + field + method
// An enum is a class whose instances are fixed constants.
// Each constant here stores its own base nightly price.
// ============================================================
public enum RoomType {

    // Each constant secretly calls RoomType(Double) constructor below
    // WEEK 2 – autoboxing: the double literal 1500.0 is auto-wrapped into Double
    STANDARD(1500.0),
    DELUXE(3000.0),
    SUITE(6000.0);

    // WEEK 2 – Enum field using Wrapper class Double (not primitive double)
    private final Double basePrice;

    // WEEK 2 – Enum constructor (called once per constant above)
    RoomType(Double basePrice) {
        this.basePrice = basePrice;
    }

    // WEEK 2 – Enum method: returns base price for this room type
    public Double getBasePrice() {
        return basePrice; // returns Double wrapper object
    }
}
