package hotel.util;

import hotel.model.Bill;
import hotel.model.Customer;
import hotel.model.Room;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

// ============================================================
// WEEK 5 – FILE I/O:
//   FileOutputStream / FileInputStream  → binary file write/read
//   FileWriter / FileReader             → text file write/read
// WEEK 6 – SERIALIZATION:
//   ObjectOutputStream.writeObject()   → converts object → bytes → file
//   ObjectInputStream.readObject()     → reads bytes → reconstructs object
// ============================================================
public class DataManager {

    // File names for serialized data (stored in project root folder)
    private static final String ROOMS_FILE     = "rooms.dat";
    private static final String CUSTOMERS_FILE = "customers.dat";
    private static final String BOOKINGS_FILE  = "bookings.dat";
    private static final String BILLS_FILE     = "bills.dat";
    private static final String LOG_FILE       = "hotel_log.txt"; // WEEK 5 – text file

    // ── WEEK 6: Save rooms list to binary file ──────────────────
    public static void saveRooms(List<Room> rooms) {
        try (// WEEK 5 – FileOutputStream: opens/creates a binary file for writing
             FileOutputStream fos = new FileOutputStream(ROOMS_FILE);
             // WEEK 6 – ObjectOutputStream: serializes Java objects into bytes
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(new ArrayList<>(rooms)); // serialize entire list
        } catch (IOException e) {
            System.err.println("Error saving rooms: " + e.getMessage());
        }
    }

    // ── WEEK 6: Load rooms from binary file ─────────────────────
    @SuppressWarnings("unchecked")
    public static List<Room> loadRooms() {
        File f = new File(ROOMS_FILE);
        if (!f.exists()) return new ArrayList<>(); // return empty list if no file yet
        try (// WEEK 5 – FileInputStream: opens binary file for reading
             FileInputStream fis = new FileInputStream(f);
             // WEEK 6 – ObjectInputStream: deserializes bytes back into Java objects
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (List<Room>) ois.readObject(); // reconstruct the list of Room objects
        } catch (Exception e) {
            System.err.println("Error loading rooms: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── WEEK 6: Save customers list ─────────────────────────────
    public static void saveCustomers(List<Customer> customers) {
        try (FileOutputStream fos = new FileOutputStream(CUSTOMERS_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(new ArrayList<>(customers));
        } catch (IOException e) {
            System.err.println("Error saving customers: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Customer> loadCustomers() {
        File f = new File(CUSTOMERS_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(f);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (List<Customer>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // ── WEEK 6: Save bookings map (roomNumber → customerId) ─────
    public static void saveBookings(HashMap<Integer, Integer> bookings) {
        try (FileOutputStream fos = new FileOutputStream(BOOKINGS_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(bookings);
        } catch (IOException e) {
            System.err.println("Error saving bookings: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static HashMap<Integer, Integer> loadBookings() {
        File f = new File(BOOKINGS_FILE);
        if (!f.exists()) return new HashMap<>();
        try (FileInputStream fis = new FileInputStream(f);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (HashMap<Integer, Integer>) ois.readObject();
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    // ── WEEK 6: Save bills list ──────────────────────────────────
    public static void saveBills(List<Bill> bills) {
        try (FileOutputStream fos = new FileOutputStream(BILLS_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(new ArrayList<>(bills));
        } catch (IOException e) {
            System.err.println("Error saving bills: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Bill> loadBills() {
        File f = new File(BILLS_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(f);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (List<Bill>) ois.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // ── WEEK 5: Append a formatted table row to the activity log ──
    // Uses FileWriter (Week 5) to write to hotel_log.txt
    // Format: fixed-width columns — DATE & TIME | TYPE | DETAILS
    public static void log(String message) {
        try {
            File f = new File(LOG_FILE);
            boolean isNew = !f.exists() || f.length() == 0;

            // WEEK 5 – FileWriter in append mode ('true' = don't overwrite existing content)
            FileWriter fw = new FileWriter(LOG_FILE, true);

            // Write the table header only once — when the file is brand new
            if (isNew) {
                fw.write("╔══════════════════════════════════════════════════════════════════════════════════════╗\n");
                fw.write("║                           HOTEL VIEW  -  ACTIVITY LOG                                ║\n");
                fw.write("╚══════════════════════════════════════════════════════════════════════════════════════╝\n");
                fw.write("\n");
                fw.write(String.format("%-26s| %-14s| %s%n", "DATE & TIME", "TYPE", "DETAILS"));
                fw.write(String.format("%-26s|%-15s|%-50s%n",
                        "-".repeat(26), "-".repeat(15), "-".repeat(50)));
            }

            // Detect the type of action from message content — for the TYPE column
            String type;
            if      (message.startsWith("Room added"))     type = "ROOM ADDED";
            else if (message.startsWith("Customer added")) type = "CUSTOMER";
            else if (message.startsWith("Booked"))         type = "BOOKING";
            else if (message.startsWith("Checkout"))       type = "CHECKOUT";
            else if (message.startsWith("Bill"))           type = "BILL";
            else if (message.startsWith("System reset"))   type = "RESET";
            else if (message.startsWith("System"))         type = "SYSTEM";
            else                                           type = "INFO";

            // Format current date and time as a readable string for the first column
            String dateTime = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd  HH:mm:ss"));

            // Write one row with fixed-width columns: date | type | details
            fw.write(String.format("%-26s| %-14s| %s%n", dateTime, type, message));
            fw.close();

        } catch (IOException e) {
            System.err.println("Log error: " + e.getMessage());
        }
    }

    // ── WEEK 5: Read entire log file using FileReader ────────────
    public static String readLog() {
        File f = new File(LOG_FILE);
        if (!f.exists()) return "(No activity logged yet)";
        StringBuilder sb = new StringBuilder();
        try (// WEEK 5 – FileReader: reads characters from a text file one by one
             FileReader fr = new FileReader(f)) {
            int ch;
            // read() returns -1 when end of file is reached
            while ((ch = fr.read()) != -1) {
                sb.append((char) ch); // cast int → char and append to result
            }
        } catch (IOException e) {
            return "Error reading log.";
        }
        return sb.toString();
    }

    // ── WEEK 5: Delete all .dat and .txt files to reset the app ──
    public static void deleteAllData() {
        for (String fileName : new String[]{
                ROOMS_FILE, CUSTOMERS_FILE, BOOKINGS_FILE, BILLS_FILE, LOG_FILE}) {
            File f = new File(fileName);
            if (f.exists()) f.delete(); // delete each file if it exists
        }
    }
}
