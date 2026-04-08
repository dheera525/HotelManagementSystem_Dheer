package hotel.util;

// ============================================================
// WEEK 7 – GENERIC CLASS: Pair<T, U>
// A reusable container holding two values of any type.
// Used throughout the service layer to return (success, message).
// Example: Pair<Boolean, String> result = hotelService.addRoom(...)
//          result.getFirst()  → true/false
//          result.getSecond() → "Room added!" or "Error..."
// ============================================================
public class Pair<T, U> {

    private T first;   // generic type T — could be Boolean, Integer, etc.
    private U second;  // generic type U — could be String, Room, etc.

    // WEEK 7 – Generic constructor: works for any combination of types
    public Pair(T first, U second) {
        this.first  = first;
        this.second = second;
    }

    // WEEK 7 – Static generic factory method: Pair.of(true, "Success!")
    // <A, B> declares new type params just for this static method
    public static <A, B> Pair<A, B> of(A a, B b) {
        return new Pair<>(a, b);
    }

    public T getFirst()  { return first; }
    public U getSecond() { return second; }

    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }
}
