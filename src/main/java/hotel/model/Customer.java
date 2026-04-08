package hotel.model;

import java.io.Serializable;
import java.time.LocalDate;

// ============================================================
// WEEK 1 – ENCAPSULATION: private fields + getters/setters
// WEEK 6 – Serializable: saved to file
// WEEK 8 – Comparable: enables Collections.sort() by name
// ============================================================
public class Customer implements Serializable, Comparable<Customer> {

    private static final long serialVersionUID = 5L;

    // WEEK 1 – ENCAPSULATION: private fields
    private Integer    customerId;       // WEEK 2 – Wrapper class Integer
    private String     name;
    private String     phone;
    private String     email;
    private Integer    bookedRoomNumber; // null if not currently booked
    private LocalDate  checkInDate;
    private LocalDate  checkOutDate;
    private int        nights;

    // WEEK 1 – CONSTRUCTOR OVERLOADING #1: basic customer
    public Customer(Integer customerId, String name, String phone) {
        this.customerId       = customerId;
        this.name             = name;
        this.phone            = phone;
        this.email            = "";
        this.bookedRoomNumber = null;
        this.nights           = 0;
    }

    // WEEK 1 – CONSTRUCTOR OVERLOADING #2: with email
    public Customer(Integer customerId, String name, String phone, String email) {
        this(customerId, name, phone); // WEEK 1 – this() delegates to constructor #1
        this.email = email;
    }

    // WEEK 8 – Comparable: used by Collections.sort() to sort customers alphabetically
    @Override
    public int compareTo(Customer other) {
        return this.name.compareTo(other.name); // alphabetical by name
    }

    // WEEK 1 – GETTERS & SETTERS
    public Integer   getCustomerId()       { return customerId; }
    public String    getName()             { return name; }
    public String    getPhone()            { return phone; }
    public String    getEmail()            { return email; }
    public Integer   getBookedRoomNumber() { return bookedRoomNumber; }
    public LocalDate getCheckInDate()      { return checkInDate; }
    public LocalDate getCheckOutDate()     { return checkOutDate; }
    public int       getNights()           { return nights; }

    public void setBookedRoomNumber(Integer n) { this.bookedRoomNumber = n; }
    public void setCheckInDate(LocalDate d)    { this.checkInDate = d; }
    public void setCheckOutDate(LocalDate d)   { this.checkOutDate = d; }
    public void setNights(int n)               { this.nights = n; }

    // Convenience: true if this customer currently has a booking
    public boolean isCheckedIn() { return bookedRoomNumber != null; }

    @Override
    public String toString() {
        return "#" + customerId + " " + name + " | " + phone
             + (isCheckedIn() ? " | Room:" + bookedRoomNumber : "");
    }
}
