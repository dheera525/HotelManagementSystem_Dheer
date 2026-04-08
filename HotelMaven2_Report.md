<style>
body { font-family: 'Segoe UI', Arial, sans-serif; font-size: 11px; line-height: 1.4; margin: 20px 25px; color: #1a1a1a; }
h1 { font-size: 20px; margin: 0 0 2px 0; }
h2 { font-size: 14px; margin: 12px 0 4px 0; border-bottom: 1.5px solid #0d1b2a; padding-bottom: 2px; color: #0d1b2a; }
h3 { font-size: 12px; margin: 8px 0 3px 0; color: #1b3a5c; }
p, li { margin: 2px 0; font-size: 11px; }
ul { margin: 2px 0; padding-left: 18px; }
table { border-collapse: collapse; width: 100%; font-size: 10px; margin: 4px 0; }
th, td { border: 1px solid #ccc; padding: 3px 6px; text-align: left; }
th { background: #0d1b2a; color: white; }
pre { background: #f4f4f4; padding: 6px 8px; font-size: 9.5px; line-height: 1.3; margin: 4px 0; border-radius: 3px; overflow-x: auto; }
code { font-size: 9.5px; }
.screenshot-box { border: 2px dashed #aaa; background: #fafafa; padding: 8px; margin: 4px 0; text-align: center; color: #666; font-size: 10px; min-height: 120px; display: flex; align-items: center; justify-content: center; }
.header-block { text-align: center; border-bottom: 2px solid #0d1b2a; padding-bottom: 6px; margin-bottom: 10px; }
.header-block p { margin: 1px 0; font-size: 11px; }
.two-col { display: flex; gap: 10px; }
.two-col > div { flex: 1; }
.page-break { page-break-after: always; }
hr { margin: 6px 0; border: none; border-top: 1px solid #ddd; }
</style>

<div class="header-block">

# HotelMaven2 — Hotel Management System
**OSDL Lab Project Report**

**Submitted by:** Dheer Vira &nbsp;&nbsp;|&nbsp;&nbsp; **Reg. No:** 240905430 &nbsp;&nbsp;|&nbsp;&nbsp; **Branch:** Computer Science and Engineering

</div>

## 1. Introduction

HotelMaven2 is a desktop **Hotel Management System** built with Java 21 and JavaFX. It manages room inventory, guest registration, booking, checkout, billing, and activity logging — demonstrating OOP concepts from Weeks 1–10 of the OSDL curriculum in one integrated application.

<div class="two-col">
<div>

### 1.1 Technology Stack
| Component | Technology |
|-----------|-----------|
| Language | Java 21 |
| GUI | JavaFX 21.0.10 |
| Build Tool | Apache Maven 4.0.0 |
| Persistence | Java Serialization + File I/O |

</div>
<div>

### 1.2 Project Scope
- Manage 3 room types: Standard (₹1,500), Deluxe (₹3,000), Suite (₹6,000)
- Customer registration with phone validation
- Async booking with thread-safe synchronization
- Auto-generated invoices with 18% GST
- Persistent activity log & serialized `.dat` data files

</div>
</div>

## 2. System Architecture

<div class="two-col">
<div>

### 2.1 Project Structure
```
HotelMaven2/
├── pom.xml
├── rooms.dat / customers.dat / bookings.dat / bills.dat
├── hotel_log.txt
└── src/main/java/hotel/
    ├── model/          # Room (abstract), StandardRoom,
    │                   # DeluxeRoom, SuiteRoom, Customer,
    │                   # Bill, RoomType (enum)
    ├── service/        # HotelService, BookingTask
    ├── util/           # DataManager, Pair<T,U>
    └── ui/             # MainApp.java (JavaFX GUI)
```

</div>
<div>

### 2.2 Class Hierarchy & Data Flow
```
        ┌────────────────────┐
        │  «abstract» Room   │
        │  + calculateTariff()│
        └─────────┬──────────┘
      ┌───────────┼───────────┐
      ▼           ▼           ▼
 StandardRoom  DeluxeRoom  SuiteRoom
 base×nights   10% off>3n  7th night
               15% seaview  free

 UI → HotelService (synchronized)
    → DataManager (.dat + log)
```

</div>
</div>

## 3. OOP Concepts Demonstrated (Weeks 1–10)

| Week | Concept | Implementation |
|------|---------|----------------|
| 1 | Encapsulation, Inheritance, Polymorphism, Abstraction | Private fields + getters; `Room` → 3 subclasses; abstract `calculateTariff()` overridden per type |
| 2 | Wrapper Classes & Enums | `Integer`/`Double` auto-boxing; `RoomType` enum with base prices |
| 3 | Multithreading | `BookingTask` implements `Runnable`, runs in daemon `Thread` with 1.5s delay |
| 4 | Synchronization | `synchronized` on `performBooking()` & `checkoutRoom()` prevents double-booking |
| 5 | File I/O | `FileWriter`/`FileReader` for activity log; try-with-resources |
| 6 | Serialization | All models implement `Serializable`; persisted to `.dat` files via `ObjectOutputStream` |
| 7 | Generics | `Pair<T,U>` class; generic factory `Pair.of()`; generic method `getItemAt(List<T>, int)` |
| 8 | Collections | `ArrayList`, `HashMap`, `Iterator`, `Collections.sort()` with `Comparable` |
| 9 | JavaFX GUI | 10-panel sidebar nav, `TableView`, `ComboBox`, `ObservableList`, CSS styling |
| 10 | Integration | All concepts combined into single cohesive application |

<div class="page-break"></div>

## 4. Features & UI Walkthrough

### 4.1 Dashboard
Displays live stats: total rooms, available rooms, registered customers, and active bookings.

<div class="screenshot-box">Screenshot 1: Dashboard — stat cards showing room/customer/booking counts</div>

<div class="two-col">
<div>

### 4.2 Add Room
Form with room number, type selector (Standard/Deluxe/Suite), and sea view toggle for Deluxe rooms. Validates for duplicate room numbers.

<div class="screenshot-box">Screenshot 2: Add Room form</div>

</div>
<div>

### 4.3 View Rooms
TableView showing all rooms with number, type, base price, status, and tariff preview. Filter toggle for available-only view.

<div class="screenshot-box">Screenshot 3: View Rooms table</div>

</div>
</div>

<div class="two-col">
<div>

### 4.4 Add Customer
Registration form with name, phone (10-digit validation), and email. Auto-assigns incrementing customer ID.

<div class="screenshot-box">Screenshot 4: Add Customer form</div>

</div>
<div>

### 4.5 Book Room (Async)
Select room + customer + nights. Background thread processes booking with loading spinner. `synchronized` prevents race conditions.

<div class="screenshot-box">Screenshot 5: Booking with spinner/success</div>

</div>
</div>

<div class="two-col">
<div>

### 4.6 Checkout & Invoice
Marks room available, generates `Bill` with polymorphic tariff, and shows receipt popup with subtotal + 18% GST + total.

<div class="screenshot-box">Screenshot 6: Checkout + Invoice popup</div>

</div>
<div>

### 4.7 Billing History & Activity Log
**Billing:** TableView of all past invoices with full breakdown.
**Log:** Timestamped entries for every action, read from `hotel_log.txt`.

<div class="screenshot-box">Screenshot 7: Billing History / Activity Log</div>

</div>
</div>

<div class="page-break"></div>

## 5. Code Highlights

### 5.1 Polymorphic Tariff Calculation
Each room subclass overrides `calculateTariff()` with unique pricing:

<div class="two-col">
<div>

```java
// StandardRoom — simple base × nights
public double calculateTariff(int nights) {
    return getBasePrice() * nights;
}

// DeluxeRoom — discounts + surcharge
public double calculateTariff(int nights) {
    double base = getBasePrice() * nights;
    double total = nights > 3 ? base * 0.90 : base;
    return hasSeaView ? total * 1.15 : total;
}
```

</div>
<div>

```java
// SuiteRoom — every 7th night free
public double calculateTariff(int nights) {
    int billable = nights - (nights / 7);
    return getBasePrice() * billable;
}
```

```java
// Thread-Safe Booking (Week 4)
public synchronized boolean performBooking(
    int roomNumber, int customerId, int nights) {
    if (!room.isAvailable()) { ... }
    room.setAvailable(false);  // atomic
    bookingsMap.put(roomNumber, customer);
}
```

</div>
</div>

### 5.2 Generic Pair & Serialization

```java
public class Pair<T, U> implements Serializable {       // Week 7 — Generics
    private final T first;  private final U second;
    public static <T, U> Pair<T, U> of(T first, U second) { return new Pair<>(first, second); }
}
// Usage: Pair<Boolean, String> result = service.addRoom(101, RoomType.DELUXE, true);
```

## 6. Output & Working Examples

<div class="two-col">
<div>

### 6.1 Sample Generated Invoice
```
╔══════════════════════════════════════╗
║         HOTEL INVOICE                ║
╚══════════════════════════════════════╝
  Bill ID    : #1
  Date       : 01-04-2026 14:30
──────────────────────────────────────
  Customer   : Dheer Vira (#1)
  Room       : #101 (DELUXE)
  Nights     : 5
  Rate/Night : ₹3000.00
──────────────────────────────────────
  Subtotal   : ₹13500.00
  GST (18%)  : ₹2430.00
══════════════════════════════════════
  TOTAL      : ₹15930.00
══════════════════════════════════════
```

</div>
<div>

### 6.2 End-to-End Workflow

| Step | Action | Result |
|------|--------|--------|
| 1 | Add Deluxe room #101 (sea view) | Room in table |
| 2 | Register "Dheer Vira" | ID #1 assigned |
| 3 | Book #101 for Customer #1, 5 nights | Spinner → booked |
| 4 | Checkout Room #101 | Invoice: ₹15,930 |
| 5 | View Billing History | Bill #1 visible |
| 6 | View Activity Log | All actions logged |

<div class="screenshot-box">Screenshot 8: Complete workflow — Rooms showing "Booked" status or Customers table</div>

</div>
</div>

## 7. Conclusion

HotelMaven2 integrates all core Java OOP concepts (Weeks 1–10) into a functional hotel management system. **Polymorphism** powers flexible room pricing, **multithreading & synchronization** enable safe concurrent booking, **serialization** provides persistence without an external database, **collections** manage data efficiently, and **JavaFX** delivers a professional desktop GUI. The project demonstrates how individual OOP concepts combine to produce a maintainable, real-world software system.

<div style="text-align: center; margin-top: 10px; color: #888; font-size: 10px;">— End of Report —</div>
