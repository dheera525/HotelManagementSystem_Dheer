package hotel.model;

import java.io.Serializable;

// ============================================================
// WEEK 1 – ABSTRACT CLASS: defines the blueprint for all room types
//           Cannot be instantiated directly (no new Room(...))
// WEEK 1 – ENCAPSULATION: all fields are private
// WEEK 1 – ABSTRACTION: calculateTariff() is abstract — subclasses must define it
// WEEK 6 – Serializable: allows Room objects to be saved to a binary file
// ============================================================
public abstract class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    // WEEK 1 – ENCAPSULATION: private fields, only accessible via getters/setters
    private Integer roomNumber;   // WEEK 2 – Wrapper class (Integer not int)
    private RoomType roomType;    // WEEK 2 – Enum field
    private boolean available;
    private String description;

    // WEEK 1 – CONSTRUCTOR OVERLOADING #1: two parameters
    public Room(Integer roomNumber, RoomType roomType) {
        this.roomNumber  = roomNumber;          // WEEK 1 – 'this' distinguishes field from param
        this.roomType    = roomType;
        this.available   = true;
        this.description = roomType.name() + " Room";
    }

    // WEEK 1 – CONSTRUCTOR OVERLOADING #2: three parameters (same name, different signature)
    public Room(Integer roomNumber, RoomType roomType, String description) {
        this(roomNumber, roomType);             // WEEK 1 – this() delegates to constructor #1
        this.description = description;
    }

    // WEEK 1 – ABSTRACT METHOD: every subclass MUST override this
    // WEEK 1 – POLYMORPHISM: same method name, different behavior per subclass
    public abstract double calculateTariff(int nights);

    // WEEK 1 – GETTERS & SETTERS (Encapsulation)
    public Integer getRoomNumber()  { return roomNumber; }
    public RoomType getRoomType()   { return roomType; }
    public boolean isAvailable()    { return available; }
    public String getDescription()  { return description; }

    public void setAvailable(boolean available)    { this.available = available; }
    public void setDescription(String description) { this.description = description; }

    // WEEK 2 – getBasePrice: returns Double from enum, auto-unboxed to double for arithmetic
    public double getBasePrice() {
        return roomType.getBasePrice(); // unboxing: Double → double
    }

    @Override
    public String toString() {
        return "Room #" + roomNumber + " [" + roomType + "] "
             + (available ? "Available" : "Booked")
             + " | ₹" + getBasePrice() + "/night";
    }
}
