<p align="center"><img src="docs/banner.svg" alt="Movie Ticket Management System" width="100%"></p>

<p align="center">

![Java 17](https://img.shields.io/badge/Java-17-orange) ![JavaFX 17](https://img.shields.io/badge/JavaFX-17-blue) ![MySQL](https://img.shields.io/badge/MySQL-8-4479A1) ![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
</p>

A **JavaFX desktop application** for browsing movies, booking seats, paying, and generating a QR-code ticket, with a separate **admin panel** for managing movies, bookings, coupons/discounts, complaints, and revenue reports.

Built for the **Programming Language II (Java)** course at Southeast University.

---

## ✨ Screens — AI Preview

> **AI-generated preview illustrations** - premium AI-generated illustrations based on the actual FXML screens and colours. These are AI-generated images, not real screenshots and not live screenshots. Run the app to see the live UI.


| Login selection | Customer dashboard |
| --- | --- |
| ![AI-generated login selection preview illustration](docs/screenshots/01-login-selection.svg) | ![AI-generated customer dashboard preview illustration](docs/screenshots/02-customer-dashboard.svg) |

| Payment | Admin dashboard |
| --- | --- |
| ![AI-generated payment preview illustration](docs/screenshots/03-payment.svg) | ![AI-generated admin dashboard preview illustration](docs/screenshots/04-admin-dashboard.svg) |

---

## ⬇️ Download

Download the Linux demo package from the [latest-demo release](https://github.com/hasan2733/movie_ticket_management_system/releases/tag/latest-demo): `movie-ticket-linux.zip`. Unzip it and run `./movie-ticket/MovieTicket`. MySQL is required (see Setup).

## Download

Download the Linux demo package from the [latest-demo release](https://github.com/hasan2733/movie_ticket_management_system/releases/tag/latest-demo): `movie-ticket-linux.zip`. Unzip it and run `./movie-ticket/MovieTicket`. MySQL is required (see Setup).

## ✨ Features

### Customer
- Register with email OTP verification and log in
- Browse and search movies, view posters/ratings, and open trailers
- Book seats for a selected show date/time (booked seats are shown and cannot be re-selected; cancelled bookings free their seats)
- Apply a coupon/discount code at payment (one coupon per booking, discounts never stack)
- Pay and get a ticket confirmation with a **QR code** (ZXing) showing the real payment method
- View booking history, search it, and cancel an eligible booking
- Write movie reviews and submit complaints
- About page

### Admin
- Register with email OTP verification and log in
- Dashboard with booking overview
- Add movies (poster upload to `movie_posters/`; 30 days of showtimes are created automatically) and manage/delete movies
- View bookings, cancel or rebook them, and view customer details
- Add coupons (fixed or percentage, with expiry) and manage discounts/coupons
- View customer complaints
- Revenue report (chart + total)

### Booking flow

1. Customer logs in → **View Movies** → select a movie → **Book**.
2. Pick show date, show time and number of seats, then select exactly that many available seats.
3. **Proceed to Payment** → optionally apply one coupon → enter the payment amount → **Process Payment**.
4. **Generate Ticket** shows the QR-code ticket. The booking then appears in **Booking History**.

---

## 🛠 Tech Stack

| Category | Technology |
| --- | --- |
| Language | Java 17 |
| UI | JavaFX 17 (controls, FXML, Swing interop) |
| Database | MySQL (`mysql-connector-j` 8.2.0) |
| Build | Maven (wrapper included: `mvnw` / `mvnw.cmd`) |
| QR code | ZXing 3.5.3 |
| Mail | Jakarta Mail 2.0.1 (registration OTP email via Gmail SMTP) |
| Tests | JUnit Jupiter 5.10.2 (test scope) |

---

## 📁 Project Structure

```text
movie_ticket_management_system/
├── docs/banner.svg                # README banner
├── docs/screenshots/              # AI-generated preview illustrations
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

## 🚀 Setup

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

### 3. Configure credentials (environment variables)

Credentials are read from environment variables — do not hard-code a password in source code:

| Variable | Default / purpose |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost/movie_ticket_db` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | *(empty)* |
| `MAIL_FROM` | Gmail address used to send the registration OTP |
| `MAIL_PASSWORD` | Gmail **app password** for that account |

Example (Linux/macOS):

```bash
export DB_USER=root
export DB_PASSWORD=your_mysql_password
export MAIL_FROM=your_gmail_address
export MAIL_PASSWORD=your_gmail_app_password
```

In an IDE, set the same variables in the run configuration. Without the two mail variables the app still runs, but registration shows "Email is not configured" when sending an OTP.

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

## 👤 Author

**Abid Hasan** — CSE, Southeast University
Portfolio: https://abidhasan27.me · GitHub: https://github.com/hasan2733

⭐ If you like this project, consider giving it a star!
