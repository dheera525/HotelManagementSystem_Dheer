// WEEK 9 – module-info.java declares which JavaFX modules this project needs
// Maven places this in src/main/java/ alongside your packages
module hotel.management {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    // Allow JavaFX internals to access these packages (needed for TableView binding)
    opens hotel.ui    to javafx.fxml, javafx.base;
    opens hotel.model to javafx.base;

    exports hotel.ui;
    exports hotel.model;
    exports hotel.service;
    exports hotel.util;
}
