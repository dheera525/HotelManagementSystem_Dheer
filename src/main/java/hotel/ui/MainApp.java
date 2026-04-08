package hotel.ui;

// ============================================================
// FILE: MainApp.java
// WEEK 9 – JavaFX: Application, Stage, Scene, all controls & layouts
//
// UI DESIGN:
//   - Left sidebar navigation (VBox of buttons) instead of tabs
//   - Right content area (StackPane) swaps panels on nav click
//   - Card-style forms with colored sections
//   - Dark navy sidebar, white card content area
// ============================================================

import hotel.model.*;
import hotel.service.BookingTask;
import hotel.service.HotelService;
import hotel.util.DataManager;
import hotel.util.Pair;
import hotel.util.PdfBillWriter;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// WEEK 9 – Every JavaFX app extends Application
public class MainApp extends Application {

    // ── Colour palette (used throughout) ──
    private static final String NAVY       = "#0f0f0f";
    private static final String NAVY_LIGHT = "#1a1a1a";
    private static final String ACCENT     = "#d0d0d0";
    private static final String GREEN      = "#595959";
    private static final String RED        = "#4a4a4a";
    private static final String ORANGE     = "#6b6b6b";
    private static final String PURPLE     = "#7a7a7a";
    private static final String CARD_BG    = "#f3f3f3";
    private static final String TEXT_DARK  = "#212529";

    // ── Font families ──
    private static final String FONT = "'Manrope', 'Avenir Next', 'Segoe UI', sans-serif";
    private static final String FONT_DISPLAY = "'Sora', 'Trebuchet MS', sans-serif";
    private static final String FONT_MONO = "'IBM Plex Mono', 'Consolas', monospace";

    // The service layer — all business logic
    private HotelService service;

    // WEEK 9 – ObservableList: auto-refreshes TableViews when data changes
    private ObservableList<RoomRow>     roomData     = FXCollections.observableArrayList();
    private ObservableList<CustomerRow> customerData = FXCollections.observableArrayList();
    private ObservableList<BillRow>     billData     = FXCollections.observableArrayList();

    // The right-side content area — swaps panels when sidebar nav is clicked
    private StackPane contentArea;

    // Status bar at the bottom
    private Label statusBar;

    // Currently active nav button (so we can highlight it)
    private Button activeNavBtn = null;

    // ============================================================
    // WEEK 9 – start(): JavaFX entry point, called by launch()
    // ============================================================
    @Override
    public void start(Stage stage) {
        service = new HotelService(); // loads serialized data (Week 6)

        // ── LEFT SIDEBAR ──────────────────────────────────────────
        // WEEK 9 – VBox: stacks nav buttons vertically
        VBox sidebar = buildSidebar();

        // ── RIGHT CONTENT AREA ───────────────────────────────────
        // WEEK 9 – StackPane: layers panels on top of each other
        // Only the "top" (visible) panel shows at a time
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #f3f3f3;");

        // Build all panels and add them to the stack (all hidden except first)
        contentArea.getChildren().addAll(
            buildDashboardPanel(),    // index 0 – shown first
            buildAddRoomPanel(),      // index 1
            buildViewRoomsPanel(),    // index 2
            buildAddCustomerPanel(),  // index 3
            buildBookingPanel(),      // index 4
            buildCheckoutPanel(),     // index 5
            buildCustomersPanel(),    // index 6
            buildBillingPanel(),      // index 7
            buildLogPanel(),          // index 8
            buildResetPanel()         // index 9
        );

        // Show only the first panel initially
        showPanel(0);

        // ── HEADER BAR ───────────────────────────────────────────
        HBox header = buildHeader();

        // ── STATUS BAR ───────────────────────────────────────────
        statusBar = new Label("  Ready");
        statusBar.setStyle("-fx-background-color:" + NAVY + "; -fx-text-fill:" + ACCENT
                + "; -fx-font-family:" + FONT + "; -fx-font-size:12; -fx-padding:6 16; -fx-pref-width:10000;");

        // ── MAIN LAYOUT ──────────────────────────────────────────
        // WEEK 9 – BorderPane: header=top, sidebar=left, content=center, status=bottom
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setLeft(sidebar);
        root.setCenter(contentArea);
        root.setBottom(statusBar);

        // WEEK 9 – Scene: wraps all content, 1100×700 window size
        Scene scene = new Scene(root, 1100, 700);

        // WEEK 9 – Stage: the actual OS window
        stage.setTitle("Hotel View");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        refreshAll(); // populate all TableViews from loaded data
    }

    // ============================================================
    // HEADER BAR
    // ============================================================
    private HBox buildHeader() {
        Label title = new Label("HOTEL VIEW");
        title.setStyle("-fx-font-family:" + FONT_DISPLAY + "; -fx-font-size:22; -fx-font-weight:bold; -fx-text-fill:#f0f0f0;");

        Label sub = new Label("OSDL Week 10 Lab  |  Weeks 1–9 Concepts");
        sub.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:11; -fx-text-fill:#b6b6b6;");

        // WEEK 9 – VBox inside HBox: stacks two labels vertically inside horizontal bar
        VBox titles = new VBox(2, title, sub);
        titles.setAlignment(Pos.CENTER_LEFT);

        HBox header = new HBox(titles);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setStyle("-fx-background-color: linear-gradient(to right," + NAVY + ","
                + NAVY_LIGHT + ");");
        return header;
    }

    // ============================================================
    // LEFT SIDEBAR NAVIGATION
    // WEEK 9 – VBox of Buttons; each button calls showPanel(index)
    // ============================================================
    private VBox buildSidebar() {
        Label menuLabel = new Label("MENU");
        menuLabel.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:10; -fx-font-weight:bold; -fx-text-fill:#8e8e8e;"
                + "-fx-padding:20 20 6 20; -fx-letter-spacing:2;");

        // Create one nav button per section
        Button[] navBtns = {
            navBtn("Dashboard",        0),
            navBtn("Add Room",          1),
            navBtn("View Rooms",        2),
            navBtn("Add Customer",      3),
            navBtn("Book Room",         4),
            navBtn("Checkout",          5),
            navBtn("Customers",         6),
            navBtn("Billing History",   7),
            navBtn("Activity Log",      8),
            navBtn("Reset All Data",    9),
        };

        // Highlight the first button by default
        setActiveBtn(navBtns[0]);
        activeNavBtn = navBtns[0];

        // Store reference so we can update highlight on click
        for (int i = 0; i < navBtns.length; i++) {
            final int idx  = i;
            final Button b = navBtns[i];
            b.setOnAction(e -> {
                // WEEK 9 – Event handling: clicking nav button switches content panel
                if (activeNavBtn != null) deactivateBtn(activeNavBtn);
                setActiveBtn(b);
                activeNavBtn = b;
                showPanel(idx);
            });
        }

        // Separator before Reset button (last item)
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#2f2f2f;");

        VBox sidebar = new VBox();
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color:" + NAVY_LIGHT + ";");
        sidebar.getChildren().add(menuLabel);
        // Add all buttons except last (Reset), then separator, then Reset
        for (int i = 0; i < navBtns.length - 1; i++) sidebar.getChildren().add(navBtns[i]);
        sidebar.getChildren().addAll(sep, navBtns[navBtns.length - 1]);

        return sidebar;
    }

    // Creates a sidebar navigation button with default style
    private Button navBtn(String label, int panelIndex) {
        Button b = new Button(label);
        b.setMaxWidth(Double.MAX_VALUE); // stretch full sidebar width
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle(navBtnStyle(false));
        return b;
    }

    private void setActiveBtn(Button b) {
        b.setStyle(navBtnStyle(true));
    }

    private void deactivateBtn(Button b) {
        b.setStyle(navBtnStyle(false));
    }

    // Returns CSS for nav button — highlighted when active=true
    private String navBtnStyle(boolean active) {
        return "-fx-background-color:" + (active ? "#242424" : "transparent") + ";"
             + "-fx-text-fill:" + (active ? ACCENT : "#a9a9a9") + ";"
             + "-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-padding:12 20;"
             + "-fx-border-color:transparent; -fx-cursor:hand;"
             + "-fx-alignment:CENTER_LEFT;";
    }

    // ── Shows only the panel at the given index in the StackPane ──
    private void showPanel(int index) {
        // WEEK 9 – StackPane: hide all children, then make one visible
        for (int i = 0; i < contentArea.getChildren().size(); i++) {
            contentArea.getChildren().get(i).setVisible(i == index);
        }
    }

    // ============================================================
    // PANEL 0 – DASHBOARD
    // Shows live counts in styled stat cards
    // ============================================================
    private VBox buildDashboardPanel() {
        VBox panel = panel();

        Label heading = heading("Dashboard");
        Label sub     = subheading("Live hotel overview");

        // Four stat cards in an HBox
        Label roomsCard    = statCard("Total Rooms",      "0", NAVY);
        Label availCard    = statCard("Available",        "0", GREEN);
        Label custCard     = statCard("Customers",        "0", PURPLE);
        Label bookCard     = statCard("Active Bookings",  "0", ORANGE);

        Button refreshBtn = actionBtn("Refresh", NAVY);
        refreshBtn.setOnAction(e -> {
            // Update each card label with live count from service
            roomsCard.setText("Total Rooms\n\n"  + service.getAllRooms().size());
            availCard.setText("Available\n\n"     + service.getAvailableRooms().size());
            custCard.setText("Customers\n\n"      + service.getAllCustomers().size());
            bookCard.setText("Active Bookings\n\n"+ service.getBookingsMap().size());
            status("Dashboard refreshed.");
        });
        refreshBtn.fire(); // trigger once on load

        // WEEK 9 – HBox: lays stat cards side by side
        HBox cards = new HBox(16, roomsCard, availCard, custCard, bookCard);
        cards.setPadding(new Insets(8, 0, 0, 0));

        panel.getChildren().addAll(heading, sub, spacer(8), refreshBtn, spacer(8), cards);
        return panel;
    }

    // ============================================================
    // PANEL 1 – ADD ROOM
    // WEEK 1: Polymorphism (addRoom creates correct subclass)
    // WEEK 2: ComboBox with Enum values, Integer.parseInt wrapper method
    // ============================================================
    private VBox buildAddRoomPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("Add Room"), subheading("Register a new room"));

        // WEEK 9 – GridPane: 2-column form layout
        GridPane form = form();

        TextField numField = field("e.g. 101");

        // WEEK 9 – ComboBox populated with WEEK 2 Enum values
        ComboBox<RoomType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(RoomType.values()); // WEEK 2 – enum constants
        typeCombo.setValue(RoomType.STANDARD);
        typeCombo.setMaxWidth(Double.MAX_VALUE);

        CheckBox seaView = new CheckBox("Sea View  (+15% surcharge — Deluxe only)");
        seaView.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-text-fill:" + TEXT_DARK + ";");
        seaView.setDisable(true);
        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean deluxe = newVal == RoomType.DELUXE;
            seaView.setDisable(!deluxe);
            if (!deluxe) seaView.setSelected(false);
        });

        Label result = resultLbl();
        Button addBtn = actionBtn("Add Room", GREEN);

        // WEEK 9 – Event handling: fires on button click
        addBtn.setOnAction(e -> {
            String numStr = numField.getText().trim();
            if (numStr.isEmpty()) { showErr(result, "Room number is required."); return; }
            try {
                // WEEK 2 – Integer.parseInt(): Wrapper class static method, String → int
                int num = Integer.parseInt(numStr);
                if (num <= 0) throw new NumberFormatException();
                // WEEK 7 – Pair<Boolean,String> return from service
                Pair<Boolean, String> res = service.addRoom(num, typeCombo.getValue(), seaView.isSelected());
                if (res.getFirst()) { showOk(result, res.getSecond()); numField.clear(); refreshAll(); }
                else showErr(result, res.getSecond());
            } catch (NumberFormatException ex) {
                showErr(result, "Room number must be a positive integer.");
            }
        });

        formRow(form, 0, "Room Number:", numField);
        formRow(form, 1, "Room Type:",   typeCombo);
        formRow(form, 2, "Options:",     seaView);
        formRow(form, 3, "",             addBtn);
        formRow(form, 4, "",             result);

        panel.getChildren().addAll(spacer(8), card(form));
        return panel;
    }

    // ============================================================
    // PANEL 2 – VIEW ROOMS (TableView)
    // WEEK 8: Iterator used inside getAvailableRooms()
    // ============================================================
    private VBox buildViewRoomsPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("All Rooms"), subheading("Browse and filter rooms"));

        // WEEK 9 – TableView with RoomRow objects
        TableView<RoomRow> table = new TableView<>(roomData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableCol(table, "Room #",      "roomNumber",  90);
        tableCol(table, "Type",        "roomType",   110);
        tableCol(table, "Status",      "status",     130);
        tableCol(table, "Base/Night",  "basePrice",  110);
        tableCol(table, "Description", "description",180);
        tableCol(table, "Tariff (1N)", "tariffOne",  120);
        table.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-control-inner-background:#f3f3f3; -fx-background-color:#f3f3f3;");

        Button all   = actionBtn("All Rooms", NAVY);
        DatePicker fromDate = new DatePicker(LocalDate.now());
        DatePicker toDate = new DatePicker(LocalDate.now().plusDays(1));
        fromDate.setMaxWidth(145);
        toDate.setMaxWidth(145);
        fromDate.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12;");
        toDate.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12;");
        TextField searchField = field("Search room #, type, status, description (optional)");
        Button searchBtn = actionBtn("Search", NAVY);
        Button clearBtn  = actionBtn("Clear", "#666");
        Button refr  = actionBtn("Refresh",         "#555");

        final boolean[] rangeMode = {false};
        Runnable applyRoomFilter = () -> {
            ObservableList<RoomRow> baseRows;
            if (rangeMode[0]) {
                LocalDate from = fromDate.getValue();
                LocalDate to = toDate.getValue();
                ObservableList<RoomRow> rangeRows = FXCollections.observableArrayList();
                if (from != null && to != null && to.isAfter(from)) {
                    service.getAvailableRoomsForRange(from, to).forEach(r -> rangeRows.add(new RoomRow(r)));
                } else {
                    status("Select a valid date range (check-out must be after check-in).");
                }
                baseRows = rangeRows;
            } else {
                baseRows = roomData;
            }
            table.setItems(filterRoomRows(baseRows, searchField.getText()));
        };

        all.setOnAction(e   -> { rangeMode[0] = false; applyRoomFilter.run(); });
        searchBtn.setOnAction(e -> {
            LocalDate from = fromDate.getValue();
            LocalDate to = toDate.getValue();
            if (from == null || to == null || !to.isAfter(from)) {
                status("Select a valid date range (check-out must be after check-in).");
                return;
            }
            rangeMode[0] = true;
            applyRoomFilter.run();
            status("Showing rooms available from " + from + " to " + to + ".");
        });
        searchField.setOnAction(e -> applyRoomFilter.run());
        clearBtn.setOnAction(e -> {
            searchField.clear();
            applyRoomFilter.run();
        });
        refr.setOnAction(e  -> {
            refreshAll();
            applyRoomFilter.run();
        });
        applyRoomFilter.run();

        HBox controls = new HBox(10, all, fromDate, toDate, searchField, searchBtn, clearBtn, refr);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(spacer(4), controls, spacer(8), table);
        return panel;
    }

    // ============================================================
    // PANEL 3 – ADD CUSTOMER
    // WEEK 1: Encapsulation — Customer fields private, set via constructor
    // ============================================================
    private VBox buildAddCustomerPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("Add Customer"), subheading("Register a new guest"));

        GridPane form = form();
        TextField nameField  = field("Full name");
        TextField phoneField = field("10-digit phone number");
        TextField emailField = field("email@example.com");
        Label result = resultLbl();
        Button addBtn = actionBtn("Add Customer", PURPLE);

        addBtn.setOnAction(e -> {
            // WEEK 7 – Pair<Boolean, String>
            Pair<Boolean, String> res = service.addCustomer(
                    nameField.getText(), phoneField.getText(), emailField.getText());
            if (res.getFirst()) {
                showOk(result, res.getSecond());
                nameField.clear(); phoneField.clear(); emailField.clear();
                refreshAll();
            } else showErr(result, res.getSecond());
        });

        formRow(form, 0, "Full Name:", nameField);
        formRow(form, 1, "Phone:",     phoneField);
        formRow(form, 2, "Email:",     emailField);
        formRow(form, 3, "",           addBtn);
        formRow(form, 4, "",           result);

        panel.getChildren().addAll(spacer(8), card(form));
        return panel;
    }

    // ============================================================
    // PANEL 4 – BOOK ROOM
    // WEEK 3: Background Thread with spinner
    // WEEK 4: synchronized bookRoom() inside service
    // WEEK 9: Platform.runLater() for thread-safe UI update
    // ============================================================
    private VBox buildBookingPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(
            heading("Book Room"),
            subheading("WEEK 3: Booking runs in a background Thread (1.5s delay)  |  WEEK 4: synchronized to prevent double-booking")
        );

        GridPane form = form();
        TextField roomField   = field("Room number");
        TextField custField   = field("Customer ID");
        TextField nightsField = field("Number of nights");
        DatePicker checkInPicker = new DatePicker(LocalDate.now());
        checkInPicker.setMaxWidth(Double.MAX_VALUE);
        checkInPicker.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12;");
        Label checkOutPreview = new Label("Enter nights to calculate checkout date");
        checkOutPreview.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12; -fx-text-fill:#2f2f2f;");
        Runnable updateDates = () -> updateBookingDatePreview(checkInPicker.getValue(), nightsField.getText(), checkOutPreview);
        nightsField.textProperty().addListener((obs, oldVal, newVal) -> updateDates.run());
        checkInPicker.valueProperty().addListener((obs, oldVal, newVal) -> updateDates.run());
        updateDates.run();

        Label offersInfo = new Label(
            "Current Offers:\n"
          + "• STANDARD: No discount (base price per night)\n"
          + "• DELUXE: 10% discount if nights > 3\n"
          + "• DELUXE Sea View: extra 15% surcharge\n"
          + "• SUITE: every 7th night is complimentary"
        );
        offersInfo.setWrapText(true);
        offersInfo.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12; -fx-text-fill:#343a40; -fx-background-color:#efefef;"
                + "-fx-border-color:#c9c9c9; -fx-border-radius:6; -fx-background-radius:6; -fx-padding:8 10;");

        Label offerPreview = new Label("Offer preview: Enter room number and nights to see applicable offer.");
        offerPreview.setWrapText(true);
        offerPreview.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12; -fx-text-fill:#2f2f2f;");
        roomField.textProperty().addListener((obs, oldVal, newVal) ->
                offerPreview.setText(buildOfferPreview(roomField.getText(), nightsField.getText(), checkInPicker.getValue())));
        nightsField.textProperty().addListener((obs, oldVal, newVal) ->
                offerPreview.setText(buildOfferPreview(roomField.getText(), nightsField.getText(), checkInPicker.getValue())));
        checkInPicker.valueProperty().addListener((obs, oldVal, newVal) ->
                offerPreview.setText(buildOfferPreview(roomField.getText(), nightsField.getText(), checkInPicker.getValue())));

        // WEEK 9 – ProgressIndicator: spinning circle shown during Thread execution
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setVisible(false);
        spinner.setPrefSize(28, 28);

        Label result  = resultLbl();
        Button bookBtn = actionBtn("Book Room", RED);

        // WEEK 9 – Event handler
        bookBtn.setOnAction(e -> {
            String rStr = roomField.getText().trim();
            String cStr = custField.getText().trim();
            String nStr = nightsField.getText().trim();
            LocalDate selectedCheckIn = checkInPicker.getValue();
            if (rStr.isEmpty() || cStr.isEmpty() || nStr.isEmpty() || selectedCheckIn == null) {
                showErr(result, "Room, customer, nights, and check-in date are required."); return;
            }
            try {
                // WEEK 2 – Integer.parseInt() — Wrapper class utility
                int roomNum = Integer.parseInt(rStr);
                int custId  = Integer.parseInt(cStr);
                int nights  = Integer.parseInt(nStr);

                bookBtn.setDisable(true);
                spinner.setVisible(true);
                showOk(result, "Booking in background thread...");

                // WEEK 3 – Launches a new Thread via BookingTask (Runnable)
                // WEEK 4 – performBooking() inside is synchronized
                service.bookRoomAsync(roomNum, custId, nights, selectedCheckIn, (success, message) -> {
                    // WEEK 9 – Platform.runLater(): UI updates MUST run on JavaFX thread
                    // We're inside a background Thread, so we schedule this on FX thread
                    Platform.runLater(() -> {
                        bookBtn.setDisable(false);
                        spinner.setVisible(false);
                        if (success) {
                            showOk(result, message);
                            roomField.clear(); custField.clear(); nightsField.clear(); checkInPicker.setValue(LocalDate.now());
                            updateDates.run();
                            refreshAll();
                        } else showErr(result, message);
                        status(message.replace("\n", " | "));
                    });
                });

            } catch (NumberFormatException ex) {
                showErr(result, "Room #, Customer ID, and Nights must all be numbers.");
                bookBtn.setDisable(false);
                spinner.setVisible(false);
            }
        });

        formRow(form, 0, "Room Number:", roomField);
        formRow(form, 1, "Customer ID:", custField);
        formRow(form, 2, "Nights:",      nightsField);
        formRow(form, 3, "Check-In:",    checkInPicker);
        formRow(form, 4, "Check-Out:",   checkOutPreview);
        formRow(form, 5, "Offers:",      offersInfo);
        formRow(form, 6, "Preview:",     offerPreview);
        formRow(form, 7, "",             new HBox(10, bookBtn, spinner));
        formRow(form, 8, "",             result);

        panel.getChildren().addAll(spacer(8), card(form));
        return panel;
    }

    // ============================================================
    // PANEL 5 – CHECKOUT + BILL POPUP
    // WEEK 4: synchronized checkout
    // WEEK 1: Polymorphism — calculateTariff() called inside Bill constructor
    // ============================================================
    private VBox buildCheckoutPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("Checkout"), subheading("Check out a guest and generate bill"));

        GridPane form = form();
        TextField roomField = field("Room number to checkout");
        Label result = resultLbl();
        Button checkoutBtn = actionBtn("Checkout & Generate Bill", ORANGE);

        checkoutBtn.setOnAction(e -> {
            String rStr = roomField.getText().trim();
            if (rStr.isEmpty()) { showErr(result, "Enter a room number."); return; }
            try {
                int roomNum = Integer.parseInt(rStr); // WEEK 2 – Integer wrapper

                // WEEK 7 – Pair<Boolean, Bill> — generic pair with Bill as second value
                Pair<Boolean, Bill> res = service.checkoutRoom(roomNum);

                if (res.getFirst() && res.getSecond() != null) {
                    Bill bill = res.getSecond();
                    showOk(result, "Checkout successful! Bill #" + bill.getBillId() + " generated.");
                    roomField.clear();
                    refreshAll();
                    exportBillPdf(bill);
                } else {
                    showErr(result, "Room #" + roomNum + " is not currently booked or not found.");
                }
            } catch (NumberFormatException ex) {
                showErr(result, "Enter a valid room number.");
            }
        });

        formRow(form, 0, "Room Number:", roomField);
        formRow(form, 1, "",             checkoutBtn);
        formRow(form, 2, "",             result);

        panel.getChildren().addAll(spacer(8), card(form));
        return panel;
    }

    private void exportBillPdf(Bill bill) {
        try {
            java.nio.file.Path pdfPath = PdfBillWriter.writeBillPdf(bill);
            status("Bill PDF saved: " + pdfPath.toString());
        } catch (IOException ex) {
            status("Could not generate bill PDF: " + ex.getMessage());
        }
    }

    // ============================================================
    // PANEL 6 – CUSTOMERS TABLE
    // WEEK 8: Collections.sort() with Comparable
    // ============================================================
    private VBox buildCustomersPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("Customers"), subheading("All registered guests"));

        TableView<CustomerRow> table = new TableView<>(customerData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableCol(table, "ID",       "customerId",   60);
        tableCol(table, "Name",     "name",        160);
        tableCol(table, "Phone",    "phone",       130);
        tableCol(table, "Email",    "email",       180);
        tableCol(table, "Room",     "roomNumber",   70);
        tableCol(table, "Nights",   "nights",       70);
        tableCol(table, "Check-In", "checkInDate", 110);
        tableCol(table, "Check-Out","checkOutDate",110);
        tableCol(table, "Status",   "status",      140);
        table.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-control-inner-background:#f3f3f3; -fx-background-color:#f3f3f3;");

        Button refr = actionBtn("Refresh", "#555");
        // WEEK 8 – Collections.sort() via service using Customer.compareTo()
        Button sort = actionBtn("Sort A-Z", NAVY);
        TextField searchField = field("Search id, name, phone, email, room, check-in, check-out, status");
        Button searchBtn = actionBtn("Search", NAVY);
        Button clearBtn  = actionBtn("Clear", "#666");

        Runnable applyCustomerFilter = () -> table.setItems(filterCustomerRows(customerData, searchField.getText()));

        refr.setOnAction(e -> { refreshAll(); applyCustomerFilter.run(); });
        sort.setOnAction(e -> {
            // WEEK 8 – getAllCustomersSorted() calls Collections.sort(list)
            List<Customer> sorted = service.getAllCustomersSorted();
            customerData.clear();
            // forEach with lambda — shorthand for a for-each loop
            sorted.forEach(c -> customerData.add(new CustomerRow(c)));
            applyCustomerFilter.run();
        });
        searchBtn.setOnAction(e -> applyCustomerFilter.run());
        searchField.setOnAction(e -> applyCustomerFilter.run());
        clearBtn.setOnAction(e -> {
            searchField.clear();
            applyCustomerFilter.run();
        });
        applyCustomerFilter.run();

        HBox btns = new HBox(10, refr, sort, searchField, searchBtn, clearBtn);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        btns.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(spacer(4), btns, spacer(8), table);
        return panel;
    }

    // ============================================================
    // PANEL 7 – BILLING HISTORY
    // Shows all past bills in a TableView
    // ============================================================
    private VBox buildBillingPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("Billing History"), subheading("All generated invoices"));

        // WEEK 9 – TableView for bills
        TableView<BillRow> table = new TableView<>(billData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableCol(table, "Bill #",     "billId",       70);
        tableCol(table, "Customer",   "customerName", 150);
        tableCol(table, "Room",       "roomNumber",    70);
        tableCol(table, "Type",       "roomType",     100);
        tableCol(table, "Nights",     "nights",        70);
        tableCol(table, "Subtotal",   "subtotal",     110);
        tableCol(table, "GST 18%",    "taxAmount",    100);
        tableCol(table, "TOTAL",      "totalAmount",  120);
        tableCol(table, "Date",       "billedAt",     150);
        table.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-control-inner-background:#f3f3f3; -fx-background-color:#f3f3f3;");

        // Generate a PDF for the selected bill
        Button viewBtn = actionBtn("Generate PDF", NAVY);
        Button refr    = actionBtn("Refresh", "#555");

        viewBtn.setOnAction(e -> {
            BillRow selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { status("Select a bill to view."); return; }
            // Find the real Bill object from service
            service.getAllBills().stream()
                .filter(b -> b.getBillId().equals(selected.getBillIdInt()))
                .findFirst()
                .ifPresent(this::exportBillPdf);
        });

        refr.setOnAction(e -> refreshAll());

        HBox btns = new HBox(10, viewBtn, refr);
        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(spacer(4), btns, spacer(8), table);
        return panel;
    }

    // ============================================================
    // PANEL 8 – ACTIVITY LOG (Week 5 – FileReader)
    // ============================================================
    private VBox buildLogPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(
            heading("Activity Log"),
            subheading("hotel_log.txt  |  Written with FileWriter (W5), Read with FileReader (W5)")
        );

        TextArea logArea = new TextArea(DataManager.readLog()); // WEEK 5 – FileReader
        logArea.setEditable(false);
        logArea.setStyle("-fx-font-family:" + FONT_MONO + "; -fx-font-size:12; -fx-control-inner-background:#f3f3f3;");
        VBox.setVgrow(logArea, Priority.ALWAYS);

        Button refr = actionBtn("Refresh Log", "#555");
        refr.setOnAction(e -> logArea.setText(DataManager.readLog())); // WEEK 5

        panel.getChildren().addAll(spacer(4), refr, spacer(8), logArea);
        return panel;
    }

    // ============================================================
    // PANEL 9 – RESET ALL DATA
    // Deletes all .dat files and clears in-memory data
    // ============================================================
    private VBox buildResetPanel() {
        VBox panel = panel();
        panel.getChildren().addAll(heading("Reset All Data"), subheading("Delete all rooms, customers, bookings and bills - start fresh"));

        Label warn = new Label("This action is permanent. All saved data will be deleted.");
        warn.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:14; -fx-text-fill:" + RED + "; -fx-font-weight:bold;");

        Label infoLbl = new Label(
            "This will:\n"
          + "  • Delete rooms.dat\n"
          + "  • Delete customers.dat\n"
          + "  • Delete bookings.dat\n"
          + "  • Delete bills.dat\n"
          + "  • Clear hotel_log.txt\n\n"
          + "The app will return to a blank state."
        );
        infoLbl.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-text-fill:#495057; -fx-line-spacing:4;");

        Label result  = resultLbl();
        Button resetBtn = actionBtn("RESET EVERYTHING", RED);
        resetBtn.setStyle(resetBtn.getStyle() + "-fx-font-size:15; -fx-padding:12 32;");

        resetBtn.setOnAction(e -> {
            // WEEK 9 – Confirmation Alert before destructive action
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Reset");
            confirm.setHeaderText("Are you sure?");
            confirm.setContentText("All rooms, customers, bookings and bills will be permanently deleted.");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    service.resetAll();             // clears memory + deletes files
                    refreshAll();                   // clears all TableViews
                    showOk(result, "All data has been reset. The app is now empty.");
                    status("System reset complete.");
                }
            });
        });

        VBox card = new VBox(16, warn, infoLbl, resetBtn, result);
        card.setPadding(new Insets(24));
        card.setStyle("-fx-background-color:" + CARD_BG + "; -fx-background-radius:10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 8, 0, 0, 2);");
        card.setMaxWidth(520);

        panel.getChildren().addAll(spacer(8), card);
        return panel;
    }

    // ============================================================
    // REFRESH — reloads all ObservableLists from the service
    // TableViews auto-update because they watch ObservableLists
    // ============================================================
    private void refreshAll() {
        // Rooms
        roomData.clear();
        service.getAllRooms().forEach(r -> roomData.add(new RoomRow(r)));

        // Customers
        customerData.clear();
        service.getAllCustomers().forEach(c -> customerData.add(new CustomerRow(c)));

        // Bills
        billData.clear();
        service.getAllBills().forEach(b -> billData.add(new BillRow(b)));
    }

    private String buildOfferPreview(String roomText, String nightsText, LocalDate checkInDate) {
        String roomInput = roomText == null ? "" : roomText.trim();
        String nightsInput = nightsText == null ? "" : nightsText.trim();

        if (roomInput.isEmpty()) {
            return "Offer preview: Enter room number, check-in date, and nights.";
        }

        int roomNumber;
        try {
            roomNumber = Integer.parseInt(roomInput);
        } catch (NumberFormatException ex) {
            return "Offer preview: Room number must be numeric.";
        }

        Room room = service.getRoomByNumber(roomNumber);
        if (room == null) {
            return "Offer preview: Room #" + roomNumber + " not found.";
        }

        int nights = -1;
        if (!nightsInput.isEmpty()) {
            try {
                nights = Integer.parseInt(nightsInput);
            } catch (NumberFormatException ex) {
                return "Offer preview: Nights must be numeric.";
            }
        }

        String offerLine;
        switch (room.getRoomType()) {
            case DELUXE:
                boolean seaView = room instanceof DeluxeRoom && ((DeluxeRoom) room).isHasSeaView();
                offerLine = "DELUXE offer: 10% off if nights > 3"
                        + (seaView ? " + 15% Sea View surcharge." : ".");
                break;
            case SUITE:
                offerLine = "SUITE offer: Every 7th night is complimentary.";
                break;
            default:
                offerLine = "STANDARD: No special discount applied.";
                break;
        }

        if (nights <= 0) {
            return "Offer preview for Room #" + roomNumber + " (" + room.getRoomType() + "): " + offerLine;
        }
        if (checkInDate == null) {
            return "Offer preview for Room #" + roomNumber + " (" + room.getRoomType() + "): "
                    + offerLine + " Select check-in date to verify availability.";
        }

        double subtotal = room.calculateTariff(nights);
        String availability = service.getRoomAvailabilityForRange(roomNumber, checkInDate, nights);
        return "Offer preview for Room #" + roomNumber + " (" + room.getRoomType() + "): "
                + offerLine + " Estimated subtotal for " + nights + " night(s): ₹"
                + String.format("%.2f", subtotal) + "\n"
                + availability;
    }

    private void updateBookingDatePreview(LocalDate checkIn, String nightsText, Label checkOutPreview) {
        if (checkIn == null) {
            checkOutPreview.setText("Select check-in date");
            return;
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        String nightsInput = nightsText == null ? "" : nightsText.trim();
        if (nightsInput.isEmpty()) {
            checkOutPreview.setText("Enter nights to calculate checkout date");
            return;
        }
        try {
            int nights = Integer.parseInt(nightsInput);
            if (nights < 1) {
                checkOutPreview.setText("Nights must be at least 1");
                return;
            }
            checkOutPreview.setText(checkIn.plusDays(nights).format(fmt));
        } catch (NumberFormatException ex) {
            checkOutPreview.setText("Nights must be numeric");
        }
    }

    private ObservableList<RoomRow> filterRoomRows(ObservableList<RoomRow> source, String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        if (q.isEmpty()) return source;

        ObservableList<RoomRow> filtered = FXCollections.observableArrayList();
        for (RoomRow r : source) {
            if (String.valueOf(r.getRoomNumber()).contains(q)
                    || containsIgnoreCase(r.getRoomType(), q)
                    || containsIgnoreCase(r.getStatus(), q)
                    || containsIgnoreCase(r.getDescription(), q)
                    || containsIgnoreCase(r.getTariffOne(), q)
                    || String.format("%.2f", r.getBasePrice()).contains(q)) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    private ObservableList<CustomerRow> filterCustomerRows(ObservableList<CustomerRow> source, String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        if (q.isEmpty()) return source;

        ObservableList<CustomerRow> filtered = FXCollections.observableArrayList();
        for (CustomerRow c : source) {
            if (String.valueOf(c.getCustomerId()).contains(q)
                    || containsIgnoreCase(c.getName(), q)
                    || containsIgnoreCase(c.getPhone(), q)
                    || containsIgnoreCase(c.getEmail(), q)
                    || containsIgnoreCase(c.getRoomNumber(), q)
                    || containsIgnoreCase(c.getNights(), q)
                    || containsIgnoreCase(c.getCheckInDate(), q)
                    || containsIgnoreCase(c.getCheckOutDate(), q)
                    || containsIgnoreCase(c.getStatus(), q)) {
                filtered.add(c);
            }
        }
        return filtered;
    }

    private boolean containsIgnoreCase(String value, String queryLower) {
        return value != null && value.toLowerCase().contains(queryLower);
    }

    // ============================================================
    // BUILDER HELPERS — reusable UI factory methods
    // ============================================================

    // Base panel: scrollable VBox with padding
    private VBox panel() {
        VBox v = new VBox(4);
        v.setPadding(new Insets(28, 32, 28, 32));
        v.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f8f8, #efefef);");
        v.setVisible(false); // hidden by default; showPanel() makes one visible
        return v;
    }

    // Large section heading label
    private Label heading(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family:" + FONT_DISPLAY + "; -fx-font-size:24; -fx-font-weight:bold; -fx-text-fill:" + TEXT_DARK + ";");
        return l;
    }

    // Smaller subtitle/description under the heading
    private Label subheading(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:12; -fx-text-fill:#6c757d;");
        return l;
    }

    // White card wrapper with shadow and padding
    private VBox card(javafx.scene.Node content) {
        VBox c = new VBox(content);
        c.setPadding(new Insets(24));
        c.setStyle("-fx-background-color:" + CARD_BG + "; -fx-background-radius:10;"
                 + "-fx-border-color:#d7d7d7; -fx-border-radius:10; -fx-border-width:1;"
                 + "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.12),14,0,0,4);");
        c.setMaxWidth(560);
        return c;
    }

    // A stat card for the dashboard
    private Label statCard(String title, String value, String color) {
        Label l = new Label(title + "\n\n" + value);
        l.setStyle("-fx-font-family:" + FONT_DISPLAY + "; -fx-font-size:15; -fx-font-weight:bold; -fx-text-fill:#f7f7f7;"
                 + "-fx-background-color: linear-gradient(to bottom, " + color + ", derive(" + color + ", -15%));"
                 + "-fx-background-radius:12; -fx-border-color:derive(" + color + ", -30%); -fx-border-radius:12;"
                 + "-fx-padding:22 26; -fx-pref-width:175; -fx-alignment:CENTER;");
        return l;
    }

    // Standard 2-column form GridPane
    private GridPane form() {
        GridPane g = new GridPane();
        g.setHgap(16); g.setVgap(14);
        ColumnConstraints c1 = new ColumnConstraints(130);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

    // Add one row (label + control) to a form GridPane
    private void formRow(GridPane g, int row, String labelText, javafx.scene.Node ctrl) {
        if (!labelText.isEmpty()) {
            Label l = new Label(labelText);
            l.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-font-weight:bold; -fx-text-fill:#495057;");
            g.add(l, 0, row);
        }
        g.add(ctrl, 1, row);
    }

    // Styled text field
    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-padding:8 10; -fx-background-radius:6;"
                  + "-fx-border-color:#ced4da; -fx-border-radius:6; -fx-text-fill:#343a40;");
        return tf;
    }

    // Coloured action button
    private Button actionBtn(String text, String color) {
        Button b = new Button(text);
        b.setStyle(buttonStyle(color, false));
        b.setOnMouseEntered(e -> b.setStyle(buttonStyle(color, true)));
        b.setOnMouseExited(e -> b.setStyle(buttonStyle(color, false)));
        return b;
    }

    private String buttonStyle(String baseColor, boolean hovered) {
        String top = hovered ? "derive(" + baseColor + ", 8%)" : "derive(" + baseColor + ", 0%)";
        String bottom = hovered ? "derive(" + baseColor + ", -10%)" : "derive(" + baseColor + ", -18%)";
        return "-fx-background-color: linear-gradient(to bottom, " + top + ", " + bottom + ");"
             + "-fx-text-fill:#f3f3f3; -fx-border-color:derive(" + baseColor + ", -30%); -fx-border-radius:7;"
             + "-fx-font-family:" + FONT + "; -fx-font-size:13; -fx-padding:9 22; -fx-background-radius:7;"
             + "-fx-cursor:hand; -fx-font-weight:bold;";
    }

    // Result label: shows success/error messages
    private Label resultLbl() {
        Label l = new Label();
        l.setWrapText(true);
        l.setMaxWidth(400);
        l.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13;");
        return l;
    }

    // Show green success message in a result label and update status bar
    private void showOk(Label l, String msg) {
        l.setText(msg);
        l.setStyle("-fx-font-family:" + FONT + "; -fx-text-fill:" + GREEN + "; -fx-font-size:13; -fx-font-weight:bold;");
        status(msg.replace("\n", " | "));
    }

    // Show red error message
    private void showErr(Label l, String msg) {
        l.setText(msg);
        l.setStyle("-fx-font-family:" + FONT + "; -fx-text-fill:" + RED + "; -fx-font-size:13; -fx-font-weight:bold;");
        status(msg);
    }

    // Update the bottom status bar
    private void status(String msg) {
        if (statusBar != null) statusBar.setText("  " + msg);
    }

    // Invisible spacer with fixed height
    private javafx.scene.layout.Region spacer(double height) {
        javafx.scene.layout.Region r = new javafx.scene.layout.Region();
        r.setPrefHeight(height);
        return r;
    }

    // Adds a typed column to a TableView using PropertyValueFactory
    @SuppressWarnings("unchecked")
    private <S, T> void tableCol(TableView<S> table, String title, String prop, double minWidth) {
        TableColumn<S, T> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setMinWidth(minWidth);
        col.setStyle("-fx-font-family:" + FONT + "; -fx-font-size:13;");
        table.getColumns().add(col);
    }

    // ============================================================
    // INNER CLASS: RoomRow — one row in the Rooms TableView
    // JavaFX Property types allow the TableView to observe changes
    // ============================================================
    public static class RoomRow {
        private final SimpleIntegerProperty roomNumber;
        private final SimpleStringProperty  roomType;
        private final SimpleStringProperty  status;
        private final SimpleDoubleProperty  basePrice;
        private final SimpleStringProperty  description;
        private final SimpleStringProperty  tariffOne;

        public RoomRow(Room r) {
            this.roomNumber  = new SimpleIntegerProperty(r.getRoomNumber());
            this.roomType    = new SimpleStringProperty(r.getRoomType().name());
            this.status      = new SimpleStringProperty(r.isAvailable() ? "Available" : "Booked");
            this.basePrice   = new SimpleDoubleProperty(r.getBasePrice());
            this.description = new SimpleStringProperty(r.getDescription());
            // WEEK 1 – Polymorphism: calculateTariff() calls the correct subclass version
            this.tariffOne   = new SimpleStringProperty("₹" + String.format("%.2f", r.calculateTariff(1)));
        }

        public int    getRoomNumber()  { return roomNumber.get(); }
        public String getRoomType()    { return roomType.get(); }
        public String getStatus()      { return status.get(); }
        public double getBasePrice()   { return basePrice.get(); }
        public String getDescription() { return description.get(); }
        public String getTariffOne()   { return tariffOne.get(); }
    }

    // ============================================================
    // INNER CLASS: CustomerRow — one row in the Customers TableView
    // ============================================================
    public static class CustomerRow {
        private final SimpleIntegerProperty customerId;
        private final SimpleStringProperty  name;
        private final SimpleStringProperty  phone;
        private final SimpleStringProperty  email;
        private final SimpleStringProperty  roomNumber;
        private final SimpleStringProperty  nights;
        private final SimpleStringProperty  checkInDate;
        private final SimpleStringProperty  checkOutDate;
        private final SimpleStringProperty  status;

        public CustomerRow(Customer c) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate today = LocalDate.now();
            this.customerId = new SimpleIntegerProperty(c.getCustomerId());
            this.name       = new SimpleStringProperty(c.getName());
            this.phone      = new SimpleStringProperty(c.getPhone());
            this.email      = new SimpleStringProperty(c.getEmail());
            this.roomNumber = new SimpleStringProperty(c.isCheckedIn() ? "#" + c.getBookedRoomNumber() : "—");
            this.nights     = new SimpleStringProperty(c.isCheckedIn() ? c.getNights() + "" : "—");
            this.checkInDate  = new SimpleStringProperty(c.isCheckedIn() && c.getCheckInDate() != null ? c.getCheckInDate().format(fmt) : "—");
            this.checkOutDate = new SimpleStringProperty(c.isCheckedIn() && c.getCheckOutDate() != null ? c.getCheckOutDate().format(fmt) : "—");
            String statusText;
            if (!c.isCheckedIn()) {
                statusText = "Not Checked In";
            } else if (c.getCheckInDate() != null && today.isBefore(c.getCheckInDate())) {
                statusText = "Will Check In";
            } else {
                statusText = "Checked In";
            }
            this.status = new SimpleStringProperty(statusText);
        }

        public int    getCustomerId() { return customerId.get(); }
        public String getName()       { return name.get(); }
        public String getPhone()      { return phone.get(); }
        public String getEmail()      { return email.get(); }
        public String getRoomNumber() { return roomNumber.get(); }
        public String getNights()     { return nights.get(); }
        public String getCheckInDate(){ return checkInDate.get(); }
        public String getCheckOutDate(){ return checkOutDate.get(); }
        public String getStatus()     { return status.get(); }
    }

    // ============================================================
    // INNER CLASS: BillRow — one row in the Billing History TableView
    // ============================================================
    public static class BillRow {
        private final SimpleIntegerProperty billId;
        private final SimpleStringProperty  customerName;
        private final SimpleIntegerProperty roomNumber;
        private final SimpleStringProperty  roomType;
        private final SimpleIntegerProperty nights;
        private final SimpleStringProperty  subtotal;
        private final SimpleStringProperty  taxAmount;
        private final SimpleStringProperty  totalAmount;
        private final SimpleStringProperty  billedAt;

        public BillRow(Bill b) {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            this.billId       = new SimpleIntegerProperty(b.getBillId());
            this.customerName = new SimpleStringProperty(b.getCustomerName());
            this.roomNumber   = new SimpleIntegerProperty(b.getRoomNumber());
            this.roomType     = new SimpleStringProperty(b.getRoomType());
            this.nights       = new SimpleIntegerProperty(b.getNights());
            this.subtotal     = new SimpleStringProperty("₹" + String.format("%.2f", b.getSubtotal()));
            this.taxAmount    = new SimpleStringProperty("₹" + String.format("%.2f", b.getTaxAmount()));
            this.totalAmount  = new SimpleStringProperty("₹" + String.format("%.2f", b.getTotalAmount()));
            this.billedAt     = new SimpleStringProperty(b.getBilledAt().format(fmt));
        }

        public int    getBillIdInt()     { return billId.get(); }
        public int    getBillId()        { return billId.get(); }
        public String getCustomerName()  { return customerName.get(); }
        public int    getRoomNumber()    { return roomNumber.get(); }
        public String getRoomType()      { return roomType.get(); }
        public int    getNights()        { return nights.get(); }
        public String getSubtotal()      { return subtotal.get(); }
        public String getTaxAmount()     { return taxAmount.get(); }
        public String getTotalAmount()   { return totalAmount.get(); }
        public String getBilledAt()      { return billedAt.get(); }
    }

    // ============================================================
    // MAIN: entry point — launch() calls start() automatically
    // ============================================================
    public static void main(String[] args) {
        launch(args); // WEEK 9 – launches the JavaFX application lifecycle
    }
}
