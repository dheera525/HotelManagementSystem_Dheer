package hotel.service;

import java.time.LocalDate;

// ============================================================
// WEEK 3 – MULTITHREADING: implements Runnable
// BookingTask simulates a time-consuming booking operation
// running in a background thread so the UI stays responsive.
// ============================================================
public class BookingTask implements Runnable {

    // ── Callback interface: called when booking completes ──
    // The GUI passes in a lambda that handles the result
    public interface BookingCallback {
        void onComplete(boolean success, String message);
    }

    private final HotelService    hotelService;
    private final Integer         roomNumber;
    private final Integer         customerId;
    private final int             nights;
    private final LocalDate       checkInDate;
    private final BookingCallback callback;

    public BookingTask(HotelService hotelService, Integer roomNumber,
                       Integer customerId, int nights, LocalDate checkInDate, BookingCallback callback) {
        this.hotelService = hotelService;
        this.roomNumber   = roomNumber;
        this.customerId   = customerId;
        this.nights       = nights;
        this.checkInDate  = checkInDate;
        this.callback     = callback;
    }

    // WEEK 3 – run() is called when the Thread starts
    // Everything in here executes on the background thread, NOT the UI thread
    @Override
    public void run() {
        try {
            // WEEK 3 – Thread.sleep(): pauses this thread for 1.5 seconds
            // Simulates a slow operation (e.g., network request, database call)
            // The GUI shows a spinner during this time — proving non-blocking behavior
            Thread.sleep(1500);

            // WEEK 4 – bookRoom() is synchronized → thread-safe call
            boolean success = hotelService.performBooking(roomNumber, customerId, nights, checkInDate);
            String message  = hotelService.getLastBookingMessage();

            // Notify the GUI with the result via callback
            if (callback != null) {
                callback.onComplete(success, message);
            }

        } catch (InterruptedException e) {
            // Thread was interrupted (e.g., app closed during booking)
            Thread.currentThread().interrupt(); // restore interrupt flag
            if (callback != null) {
                callback.onComplete(false, "Booking was interrupted.");
            }
        }
    }
}
