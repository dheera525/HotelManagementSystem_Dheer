package hotel.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ============================================================
// Bill.java – Stores a complete billing record after checkout
// WEEK 6 – Serializable: bills are saved to bills.dat file
// ============================================================
public class Bill implements Serializable {

    private static final long serialVersionUID = 6L;

    // Billing details
    private Integer    billId;
    private String     customerName;
    private Integer    customerId;
    private Integer    roomNumber;
    private String     roomType;
    private int        nights;
    private double     ratePerNight;
    private double     subtotal;
    private double     taxRate   = 0.18;  // 18% GST
    private double     taxAmount;
    private double     totalAmount;
    private LocalDateTime billedAt;

    // ── Constructor: auto-calculates tax and total ──
    public Bill(Integer billId, Customer customer, Room room) {
        this.billId        = billId;
        this.customerName  = customer.getName();
        this.customerId    = customer.getCustomerId();
        this.roomNumber    = room.getRoomNumber();
        this.roomType      = room.getRoomType().name();
        this.nights        = customer.getNights();
        this.ratePerNight  = room.getBasePrice();
        // WEEK 1 – Polymorphism: calculateTariff() calls the correct subclass version
        this.subtotal      = room.calculateTariff(nights);
        this.taxAmount     = subtotal * taxRate;
        this.totalAmount   = subtotal + taxAmount;
        this.billedAt      = LocalDateTime.now();
    }

    // ── Generates a printable receipt string ──
    public String generateReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return  "╔══════════════════════════════════════╗\n"
              + "║             HOTEL INVOICE            ║\n"
              + "╚══════════════════════════════════════╝\n"
              + "  Bill ID    : #" + billId + "\n"
              + "  Date       : " + billedAt.format(fmt) + "\n"
              + "──────────────────────────────────────\n"
              + "  Customer   : " + customerName + " (#" + customerId + ")\n"
              + "  Room       : #" + roomNumber + " (" + roomType + ")\n"
              + "  Nights     : " + nights + "\n"
              + "  Rate/Night : ₹" + String.format("%.2f", ratePerNight) + "\n"
              + "──────────────────────────────────────\n"
              + "  Subtotal   : ₹" + String.format("%.2f", subtotal) + "\n"
              + "  GST (18%)  : ₹" + String.format("%.2f", taxAmount) + "\n"
              + "══════════════════════════════════════\n"
              + "  TOTAL      : ₹" + String.format("%.2f", totalAmount) + "\n"
              + "══════════════════════════════════════\n";
    }

    // Getters
    public Integer       getBillId()       { return billId; }
    public String        getCustomerName() { return customerName; }
    public Integer       getCustomerId()   { return customerId; }
    public Integer       getRoomNumber()   { return roomNumber; }
    public String        getRoomType()     { return roomType; }
    public int           getNights()       { return nights; }
    public double        getSubtotal()     { return subtotal; }
    public double        getTaxAmount()    { return taxAmount; }
    public double        getTotalAmount()  { return totalAmount; }
    public LocalDateTime getBilledAt()     { return billedAt; }
}
