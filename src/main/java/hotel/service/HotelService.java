package hotel.service;

import hotel.model.*;
import hotel.util.DataManager;
import hotel.util.Pair;

import java.time.LocalDate;
import java.util.*;

// ============================================================
// WEEK 4 – SYNCHRONIZATION: synchronized methods prevent race conditions
// WEEK 7 – GENERICS: Pair<Boolean,String> return type, generic method
// WEEK 8 – COLLECTIONS: ArrayList, HashMap, Iterator, Collections.sort()
// ============================================================
public class HotelService {

    // WEEK 8 – ArrayList: ordered list of all rooms
    private List<Room>     rooms     = new ArrayList<>();

    // WEEK 8 – ArrayList: ordered list of all customers
    private List<Customer> customers = new ArrayList<>();

    // WEEK 8 – HashMap: maps roomNumber → Customer for instant booking lookup
    private Map<Integer, Customer> bookingsMap = new HashMap<>();

    // WEEK 8 – ArrayList: all past bills
    private List<Bill> bills = new ArrayList<>();

    // Tracks the last booking result so BookingTask can retrieve it
    private boolean lastBookingSuccess;
    private String  lastBookingMessage;

    // Auto-incrementing IDs
    private int nextCustomerId = 1;
    private int nextBillId     = 1;

    // ── Constructor: load all persisted data on startup ──────────
    public HotelService() {
        // WEEK 6 – Deserialize all data from .dat files
        rooms     = DataManager.loadRooms();
        customers = DataManager.loadCustomers();
        bills     = DataManager.loadBills();

        // Rebuild active-booking view from customer booking ranges.
        refreshAllRoomStates(LocalDate.now());

        // Legacy fallback for older saved booking format.
        HashMap<Integer, Integer> savedBookings = DataManager.loadBookings();
        if (bookingsMap.isEmpty() && !savedBookings.isEmpty()) {
            LocalDate today = LocalDate.now();
            for (Map.Entry<Integer, Integer> entry : savedBookings.entrySet()) {
                Customer c = findCustomerById(entry.getValue());
                Room     r = findRoomByNumber(entry.getKey());
                if (c != null && r != null) {
                    if (c.getCheckInDate() == null) c.setCheckInDate(today);
                    if (c.getCheckOutDate() == null) {
                        int nights = c.getNights() > 0 ? c.getNights() : 1;
                        c.setCheckOutDate(c.getCheckInDate().plusDays(nights));
                    }
                    bookingsMap.put(entry.getKey(), c);
                    r.setAvailable(false);
                }
            }
        }

        // Set ID counters so new IDs don't collide with loaded ones
        if (!customers.isEmpty())
            nextCustomerId = customers.stream().mapToInt(Customer::getCustomerId).max().getAsInt() + 1;
        if (!bills.isEmpty())
            nextBillId = bills.stream().mapToInt(Bill::getBillId).max().getAsInt() + 1;

        DataManager.log("System started. Rooms: " + rooms.size() + ", Customers: " + customers.size());
    }

    // ============================================================
    // ROOM MANAGEMENT
    // ============================================================

    // WEEK 1 – Polymorphism: creates the correct subclass based on RoomType
    // WEEK 7 – Returns Pair<Boolean, String> (generic class)
    public Pair<Boolean, String> addRoom(int roomNumber, RoomType type, boolean seaView) {
        // Allowed layout:
        // 101-108 -> STANDARD, 201-208 -> DELUXE, 301-308 -> SUITE
        int floor = roomNumber / 100;
        int roomIndex = roomNumber % 100;
        if (floor < 1 || floor > 3 || roomIndex < 1 || roomIndex > 8) {
            return Pair.of(false, "Allowed room numbers: 101-108, 201-208, 301-308.");
        }

        RoomType expectedType;
        switch (floor) {
            case 1: expectedType = RoomType.STANDARD; break;
            case 2: expectedType = RoomType.DELUXE;   break;
            case 3: expectedType = RoomType.SUITE;    break;
            default:
                return Pair.of(false, "Invalid floor for room number.");
        }

        if (type != expectedType) {
            return Pair.of(false, "Floor " + floor + " is only for " + expectedType
                    + " rooms. Room #" + roomNumber + " cannot be added as " + type + ".");
        }
        if (seaView && type != RoomType.DELUXE) {
            return Pair.of(false, "Sea View option is available only for DELUXE rooms.");
        }

        // WEEK 8 – Iterator: check for duplicate room numbers
        Iterator<Room> it = rooms.iterator();
        while (it.hasNext()) {
            if (it.next().getRoomNumber().equals(roomNumber))
                return Pair.of(false, "Room #" + roomNumber + " already exists.");
        }

        // WEEK 1 – Polymorphism: switch decides which concrete subclass to instantiate
        Room newRoom;
        switch (type) {
            case DELUXE:  newRoom = new DeluxeRoom(roomNumber, seaView); break;
            case SUITE:   newRoom = new SuiteRoom(roomNumber);           break;
            default:      newRoom = new StandardRoom(roomNumber);        break;
        }

        rooms.add(newRoom); // WEEK 8 – ArrayList.add()
        persistAll();
        DataManager.log("Room added: " + newRoom);
        return Pair.of(true, "Room #" + roomNumber + " (" + type + ") added successfully!");
    }

    // WEEK 8 – Returns unmodifiable view of the ArrayList
    public List<Room> getAllRooms() {
        return Collections.unmodifiableList(rooms);
    }

    // WEEK 8 – Iterator: traverse list and collect only available rooms
    public List<Room> getAvailableRooms() {
        List<Room> available = new ArrayList<>();
        Iterator<Room> it = rooms.iterator(); // WEEK 8 – explicit Iterator
        while (it.hasNext()) {
            Room r = it.next();
            if (r.isAvailable()) available.add(r);
        }
        return available;
    }

    public synchronized List<Room> getAvailableRoomsForRange(LocalDate checkInDate, LocalDate checkOutDate) {
        List<Room> available = new ArrayList<>();
        if (checkInDate == null || checkOutDate == null || !checkOutDate.isAfter(checkInDate)) {
            return available;
        }
        for (Room r : rooms) {
            Customer overlapping = findOverlappingBooking(r.getRoomNumber(), checkInDate, checkOutDate);
            if (overlapping == null) available.add(r);
        }
        return available;
    }

    // ============================================================
    // CUSTOMER MANAGEMENT
    // ============================================================

    public Pair<Boolean, String> addCustomer(String name, String phone, String email) {
        // Input validation
        String cleanedName = name == null ? "" : name.trim();
        String cleanedEmail = email == null ? "" : email.trim();
        if (cleanedName.isEmpty())
            return Pair.of(false, "Name cannot be empty.");
        if (!cleanedName.matches("[A-Za-z ]+"))
            return Pair.of(false, "Name can contain only alphabets.");
        if (phone == null || !phone.matches("\\d{10}"))
            return Pair.of(false, "Phone must be exactly 10 digits.");
        if (!cleanedEmail.isEmpty() && !cleanedEmail.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
            return Pair.of(false, "Enter a valid email ID (example@domain.com).");

        Customer c = new Customer(nextCustomerId++, cleanedName, phone, cleanedEmail);
        customers.add(c); // WEEK 8 – ArrayList.add()
        persistAll();
        DataManager.log("Customer added: " + c);
        return Pair.of(true, "Customer '" + cleanedName + "' added! (ID: " + c.getCustomerId() + ")");
    }

    public List<Customer> getAllCustomers() {
        return Collections.unmodifiableList(customers);
    }

    // WEEK 8 – Collections.sort() using Customer.compareTo() (Comparable)
    public List<Customer> getAllCustomersSorted() {
        List<Customer> sorted = new ArrayList<>(customers);
        Collections.sort(sorted); // sorts alphabetically using compareTo()
        return sorted;
    }

    // ============================================================
    // BOOKING
    // WEEK 4 – synchronized: only one thread can execute at a time
    // Prevents race condition where two threads book the same room simultaneously
    // ============================================================
    public synchronized boolean performBooking(int roomNumber, int customerId, int nights, LocalDate checkInDate) {
        if (nights < 1) {
            lastBookingSuccess = false;
            lastBookingMessage = "Nights must be at least 1.";
            return false;
        }
        if (checkInDate == null) {
            lastBookingSuccess = false;
            lastBookingMessage = "Check-in date is required.";
            return false;
        }
        if (checkInDate.isBefore(LocalDate.now())) {
            lastBookingSuccess = false;
            lastBookingMessage = "Check-in date cannot be in the past.";
            return false;
        }

        LocalDate checkOutDate = checkInDate.plusDays(nights);

        Room room = findRoomByNumber(roomNumber);
        if (room == null) {
            lastBookingSuccess = false;
            lastBookingMessage = "Room #" + roomNumber + " not found.";
            return false;
        }

        Customer overlappingBooking = findOverlappingBooking(roomNumber, checkInDate, checkOutDate);
        if (overlappingBooking != null) {
            lastBookingSuccess = false;
            lastBookingMessage = "Room #" + roomNumber + " is already booked from "
                    + overlappingBooking.getCheckInDate() + " to " + overlappingBooking.getCheckOutDate() + ".";
            return false;
        }

        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            lastBookingSuccess = false;
            lastBookingMessage = "Customer #" + customerId + " not found.";
            return false;
        }
        if (customer.isCheckedIn()) {
            lastBookingSuccess = false;
            lastBookingMessage = customer.getName() + " already has a booking (Room #" + customer.getBookedRoomNumber() + ").";
            return false;
        }

        // WEEK 1 – Polymorphism: calculateTariff() dispatches to correct subclass
        double tariff = room.calculateTariff(nights);

        // Update state
        customer.setBookedRoomNumber(roomNumber);
        customer.setNights(nights);
        customer.setCheckInDate(checkInDate);
        customer.setCheckOutDate(checkOutDate);
        refreshRoomState(roomNumber, LocalDate.now());

        persistAll();
        DataManager.log("Booked Room #" + roomNumber + " → " + customer.getName()
                + " | " + checkInDate + " to " + checkOutDate
                + " | " + nights + " nights | ₹" + String.format("%.2f", tariff));

        lastBookingSuccess = true;
        lastBookingMessage = "Room #" + roomNumber + " booked for " + customer.getName()
                + "\nCheck-In: " + checkInDate + "  |  Check-Out: " + checkOutDate
                + "\nNights: " + nights + "  |  Tariff: ₹" + String.format("%.2f", tariff);
        return true;
    }

    // WEEK 3 – Launches booking in a background Thread
    public void bookRoomAsync(int roomNum, int custId, int nights, LocalDate checkInDate,
                               BookingTask.BookingCallback callback) {
        // WEEK 3 – Create a Runnable task and wrap it in a Thread
        BookingTask task   = new BookingTask(this, roomNum, custId, nights, checkInDate, callback);
        Thread      thread = new Thread(task); // WEEK 3 – Thread constructor takes Runnable
        thread.setDaemon(true); // daemon thread: auto-stops when app closes
        thread.start();         // WEEK 3 – starts the thread, calls run() in background
    }

    public boolean getLastBookingSuccess()  { return lastBookingSuccess; }
    public String  getLastBookingMessage()  { return lastBookingMessage; }

    // ============================================================
    // CHECKOUT + BILLING
    // WEEK 4 – synchronized checkout
    // ============================================================
    public synchronized Pair<Boolean, Bill> checkoutRoom(int roomNumber) {
        Room room = findRoomByNumber(roomNumber);
        if (room == null)
            return Pair.of(false, null);

        Customer customer = bookingsMap.get(roomNumber); // WEEK 8 – HashMap.get()
        if (customer == null)
            customer = findActiveBookingForRoom(roomNumber, LocalDate.now());
        if (customer == null)
            return Pair.of(false, null);

        // Create bill BEFORE resetting state (needs current nights value)
        Bill bill = new Bill(nextBillId++, customer, room); // WEEK 1 – Polymorphism inside Bill
        bills.add(bill);

        // Reset room and customer state
        customer.setBookedRoomNumber(null);
        customer.setCheckInDate(null);
        customer.setCheckOutDate(null);
        customer.setNights(0);
        bookingsMap.remove(roomNumber); // WEEK 8 – HashMap.remove()
        refreshRoomState(roomNumber, LocalDate.now());

        persistAll();
        DataManager.log("Checkout: Room #" + roomNumber + " | " + customer.getName()
                + " | Bill #" + bill.getBillId() + " | ₹" + String.format("%.2f", bill.getTotalAmount()));

        return Pair.of(true, bill); // WEEK 7 – Pair<Boolean, Bill>
    }

    // ============================================================
    // BILLING HISTORY
    // ============================================================
    public List<Bill> getAllBills() {
        return Collections.unmodifiableList(bills);
    }

    // ============================================================
    // RESET (delete all data, start fresh)
    // ============================================================
    public void resetAll() {
        rooms.clear();
        customers.clear();
        bookingsMap.clear();
        bills.clear();
        nextCustomerId = 1;
        nextBillId     = 1;
        DataManager.deleteAllData();
        DataManager.log("System reset to factory defaults.");
    }

    // ============================================================
    // HELPERS
    // WEEK 7 – Generic utility method: find item in any list
    // ============================================================
    public <T> T getItemAt(List<T> list, int index) {
        if (index < 0 || index >= list.size()) return null;
        return list.get(index); // WEEK 7 – generic method
    }

    public Map<Integer, Customer> getBookingsMap() {
        return Collections.unmodifiableMap(bookingsMap);
    }

    private Room findRoomByNumber(int num) {
        for (Room r : rooms) if (r.getRoomNumber().equals(num)) return r;
        return null;
    }

    public Room getRoomByNumber(int num) { return findRoomByNumber(num); }

    public synchronized String getRoomAvailabilityForRange(int roomNumber, LocalDate checkInDate, int nights) {
        Room room = findRoomByNumber(roomNumber);
        if (room == null) return "Availability: Room #" + roomNumber + " not found.";
        if (checkInDate == null) return "Availability: Select check-in date.";
        if (nights < 1) return "Availability: Nights must be at least 1.";

        LocalDate checkOutDate = checkInDate.plusDays(nights);
        Customer overlappingBooking = findOverlappingBooking(roomNumber, checkInDate, checkOutDate);
        if (overlappingBooking == null) {
            return "Availability: Available for " + checkInDate + " to " + checkOutDate + ".";
        }
        return "Availability: Not available for selected dates (booked from "
                + overlappingBooking.getCheckInDate() + " to " + overlappingBooking.getCheckOutDate() + ").";
    }

    private Customer findCustomerById(int id) {
        for (Customer c : customers) if (c.getCustomerId().equals(id)) return c;
        return null;
    }

    private Customer findOverlappingBooking(int roomNumber, LocalDate newCheckIn, LocalDate newCheckOut) {
        for (Customer c : customers) {
            if (c.getBookedRoomNumber() == null || !c.getBookedRoomNumber().equals(roomNumber)) continue;
            LocalDate existingCheckIn = c.getCheckInDate();
            LocalDate existingCheckOut = c.getCheckOutDate();
            if (existingCheckIn == null || existingCheckOut == null) continue;

            // Overlap on half-open intervals: [checkIn, checkOut)
            if (newCheckIn.isBefore(existingCheckOut) && existingCheckIn.isBefore(newCheckOut)) {
                return c;
            }
        }
        return null;
    }

    private Customer findActiveBookingForRoom(int roomNumber, LocalDate referenceDate) {
        for (Customer c : customers) {
            if (c.getBookedRoomNumber() == null || !c.getBookedRoomNumber().equals(roomNumber)) continue;
            LocalDate checkIn = c.getCheckInDate();
            LocalDate checkOut = c.getCheckOutDate();

            // Legacy data fallback: if dates were missing but room was booked, treat as active.
            if (checkIn == null || checkOut == null) return c;

            if (!referenceDate.isBefore(checkIn) && referenceDate.isBefore(checkOut)) return c;
        }
        return null;
    }

    private void refreshRoomState(int roomNumber, LocalDate referenceDate) {
        Room room = findRoomByNumber(roomNumber);
        if (room == null) return;

        Customer active = findActiveBookingForRoom(roomNumber, referenceDate);
        if (active == null) {
            room.setAvailable(true);
            bookingsMap.remove(roomNumber);
        } else {
            room.setAvailable(false);
            bookingsMap.put(roomNumber, active);
        }
    }

    private void refreshAllRoomStates(LocalDate referenceDate) {
        bookingsMap.clear();
        for (Room room : rooms) {
            Customer active = findActiveBookingForRoom(room.getRoomNumber(), referenceDate);
            if (active == null) {
                room.setAvailable(true);
            } else {
                room.setAvailable(false);
                bookingsMap.put(room.getRoomNumber(), active);
            }
        }
    }

    // Persist all data to files after every change
    private void persistAll() {
        DataManager.saveRooms(rooms);
        DataManager.saveCustomers(customers);
        DataManager.saveBills(bills);

        // Build a simple roomNumber → customerId map for saving bookings
        HashMap<Integer, Integer> bookingIds = new HashMap<>();
        for (Map.Entry<Integer, Customer> e : bookingsMap.entrySet())
            bookingIds.put(e.getKey(), e.getValue().getCustomerId());
        DataManager.saveBookings(bookingIds);
    }
}
