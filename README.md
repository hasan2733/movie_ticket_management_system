# 🎬 Movie Ticket Management System

A **JavaFX desktop application** for browsing movies, booking seats, paying, and generating a QR-code ticket, with a separate **admin panel** for managing movies, bookings, coupons/discounts, complaints, and revenue reports.

Built for the **Programming Language II (Java)** course at Southeast University.

---

## Features

### Customer
- Register and log in
- Browse available movies and showtimes
- Book seats for a selected showtime
- Apply coupon/discount codes at payment
- View booking history
- Ticket confirmation with a **QR code** (ZXing)
- Write movie reviews and submit complaints
- About page

### Admin
- Register and log in
- Dashboard with booking overview
- Add and manage movies (with posters in `movie_posters/`)
- View bookings
- Add coupons and manage discounts/coupons
- View customer complaints
- Revenue report

---

## Tech Stack

| Category | Technology |
| --- | --- |
| Language | Java 17 |
| UI | JavaFX 17 (controls, FXML, Swing interop) |
| Database | MySQL (`mysql-connector-j` 8.2.0) |
| Build | Maven (wrapper included: `mvnw` / `mvnw.cmd`) |
| QR code | ZXing 3.5.3 |
| Mail library | Jakarta Mail 2.0.1 (dependency) |
| Tests | JUnit Jupiter 5.10.2 (test scope) |

---

## Project Structure

```text
movie_ticket_management_system/
├── movie_posters/                 # Uploaded movie poster images
├── pom.xml
├── mvnw / mvnw.cmd                # Maven wrapper
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── bd/edu/seu/ticket_booking/
    │       ├── HelloApplication.java      # Entry point
    │       ├── AdminController/           # Admin screens
    │       ├── CustomerContoller/         # Customer screens
    │       ├── DB/DBConnection.java       # MySQL connection
    │       ├── Login/                     # Login selection
    │       ├── Model/                     # Movie, Booking, Review, ...
    │       └── Utitlity/                  # Current user/booking/movie state
    └── resources/bd/edu/seu/ticket_booking/
        ├── *.fxml                         # One FXML per screen
        └── images
```

> Note: the package names `CustomerContoller` and `Utitlity` keep their original spelling so FXML/module references stay consistent.

---

## Setup

### Prerequisites
- JDK 17 or newer
- MySQL Server running locally

### 1. Clone

```bash
git clone https://github.com/hasan2733/movie_ticket_management_system.git
cd movie_ticket_management_system
```

### 2. Create the database

Create a MySQL database named `movie_ticket_db`. The application expects the tables used by its controllers (for example `bookings`, `booking_seats`, `payments`, `booking_history`, and `discounts`); a ready-made SQL dump is **not** included in this repository yet, so the schema must exist before booking/payment flows will work.

### 3. Configure database credentials

Credentials are read from environment variables — do not hard-code a password in source code:

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost/movie_ticket_db` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | *(empty)* |

Example (Linux/macOS):

```bash
export DB_USER=root
export DB_PASSWORD=your_mysql_password
```

In an IDE, set the same variables in the run configuration.

### 4. Run

```bash
./mvnw javafx:run
```

On Windows:

```bat
mvnw.cmd javafx:run
```

The app opens on the login-selection screen; choose **Customer** or **Admin**.

---

## Author

**Abid Hasan** — CSE, Southeast University  
Portfolio: https://abidhasan27.me · GitHub: https://github.com/hasan2733

⭐ If you like this project, consider giving it a star!
