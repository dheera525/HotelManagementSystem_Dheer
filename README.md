# Hotel Management System

A Java 21 and JavaFX desktop application for managing hotel rooms, customers, bookings, checkout, billing, and activity logs.

## Tech Stack

- Java 21
- JavaFX 21
- Maven
- File-based persistence using serialized `.dat` files

## Features

- Room management for Standard, Deluxe, and Suite rooms
- Customer registration with validation
- Thread-safe room booking flow
- Checkout with GST-based billing
- Billing history and activity log views
- Persistent local storage for rooms, customers, bookings, and bills

## Project Structure

- `src/main/java/hotel/model` - domain models
- `src/main/java/hotel/service` - booking and hotel service logic
- `src/main/java/hotel/ui` - JavaFX application UI
- `src/main/java/hotel/util` - persistence and helper utilities
- `HotelMaven2_Report.md` - project report

## Run The App

### Option 1: Maven

```bash
mvn javafx:run
```

### Option 2: macOS helper script

```bash
./run_mac.sh
```

## Notes

- Build output, generated bills, log files, and local `.dat` persistence files are intentionally ignored from git.
- The Markdown report is included in the repository; generated PDF exports are not.
