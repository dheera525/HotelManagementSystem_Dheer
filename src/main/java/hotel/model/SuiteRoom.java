package hotel.model;

// ============================================================
// WEEK 1 – INHERITANCE + POLYMORPHISM
// Suite rule: every 7th night is complimentary (free)
// ============================================================
public class SuiteRoom extends Room {

    private static final long serialVersionUID = 4L;

    public SuiteRoom(Integer roomNumber) {
        super(roomNumber, RoomType.SUITE, "Luxury Suite"); // WEEK 1 – super
    }

    // WEEK 1 – POLYMORPHISM: unique pricing rule vs Standard and Deluxe
    @Override
    public double calculateTariff(int nights) {
        int billableNights = nights - (nights / 7); // every 7th night is free
        return getBasePrice() * billableNights;       // WEEK 2 – unboxing
    }

    @Override
    public String toString() {
        return "[SUITE] " + super.toString();
    }
}
