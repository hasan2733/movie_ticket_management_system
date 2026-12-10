package bd.edu.seu.ticket_booking.CustomerContoller;

import bd.edu.seu.ticket_booking.DB.DBConnection;
import bd.edu.seu.ticket_booking.HelloApplication;
import bd.edu.seu.ticket_booking.Utitlity.CurrentBooking;
import bd.edu.seu.ticket_booking.Utitlity.CurrentUser;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;
import java.util.List;
import java.util.UUID;


public class PaymentController implements Initializable {

    @FXML
    private Label movieLabel;
    @FXML
    private Label showTimeLabel;
    @FXML
    private Label seatsLabel;
    @FXML
    private Label totalAmountLabel;
    @FXML
    private Label paymentStatusLabel;
    @FXML
    private TextField paymentAmountField;
    @FXML
    private TextField couponField;
    @FXML
    private Label discountLabel;

    private double totalAmount;
    private double originalAmount;
    private String appliedCouponCode;
    private boolean paymentProcessed = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        movieLabel.setText(CurrentBooking.getMovieTitle() != null ? CurrentBooking.getMovieTitle() : "Unknown Movie");
        showTimeLabel.setText(CurrentBooking.getShowDate() + " " + CurrentBooking.getShowTime());
        List<String> selectedSeats = CurrentBooking.getSelectedSeats();
        seatsLabel.setText(selectedSeats != null && !selectedSeats.isEmpty()
                ? String.join(", ", selectedSeats) : "None");
        totalAmount = CurrentBooking.getTotalPrice();
        originalAmount = CurrentBooking.getOriginalTotalPrice() > 0
                ? CurrentBooking.getOriginalTotalPrice() : totalAmount;
        appliedCouponCode = CurrentBooking.getCouponCode();
        if (appliedCouponCode != null && discountLabel != null) {
            discountLabel.setText("Coupon " + appliedCouponCode + " applied");
        }
        totalAmountLabel.setText(String.format("৳%.2f", totalAmount));
        if (CurrentBooking.getBookingId() > 0) {
            paymentProcessed = true;
            paymentStatusLabel.setText("Payment Successful!");
            paymentStatusLabel.setStyle("-fx-text-fill: #27ae60;");
        }
    }

    @FXML
    private void applyCoupon() {
        if (paymentProcessed) {
            showAlert("Info", "Payment is already completed for this booking.");
            return;
        }
        String code = couponField.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            showAlert("Error", "Please enter a coupon code.");
            return;
        }
        try {
            Connection connection = DBConnection.getConnection();
            String sql = "select type, value from discounts where code = ? and expiry_date >= CURDATE()";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String type = rs.getString("type");
                double value = rs.getDouble("value");
                if (code.equals(appliedCouponCode)) {
                    showAlert("Info", "This coupon is already applied.");
                    return;
                }
                // Always discount from the original amount so repeated
                // clicks (or a different coupon) never stack discounts.
                double discount = "FIXED".equalsIgnoreCase(type)
                        ? value
                        : (originalAmount * value) / 100.0;
                discount = Math.max(0, Math.min(originalAmount, discount));
                totalAmount = Math.max(0, originalAmount - discount);
                appliedCouponCode = code;
                CurrentBooking.setTotalPrice(totalAmount);
                CurrentBooking.setCouponCode(code);

                totalAmountLabel.setText(String.format("৳%.2f", totalAmount));
                if (discountLabel != null) {
                    discountLabel.setText(String.format("Coupon %s applied: -৳%.2f", code, discount));
                }
                showAlert("Success", String.format("Coupon applied successfully! Discount: ৳%.2f", discount));
            } else {
                showAlert("Invalid", "Coupon code is invalid or expired.");
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to apply coupon: " + e.getMessage());
        }
    }

    @FXML
    private void processPayment() {
        if (paymentProcessed) {
            showAlert("Info", "Payment is already completed for this booking. Please generate your ticket.");
            return;
        }
        try {
            double paidAmount = Double.parseDouble(paymentAmountField.getText().trim());
            if (!Double.isFinite(paidAmount) || paidAmount < 0) {
                throw new NumberFormatException("Invalid amount");
            }
            if (paidAmount >= totalAmount) {
                if (savePaymentToDatabase(paidAmount)) {
                    paymentStatusLabel.setText("Payment Successful!");
                    paymentStatusLabel.setStyle("-fx-text-fill: #27ae60;");
                    paymentProcessed = true;
                    showAlert("Success", "Payment processed successfully! You can now generate your ticket.");
                } else {
                    paymentStatusLabel.setText("Payment Failed!");
                    paymentStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    paymentProcessed = false;
                }
            } else {
                paymentStatusLabel.setText("Insufficient Amount!");
                paymentStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
                paymentProcessed = false;
                showAlert("Error", "Please pay the full amount of ৳" + String.format("%.2f", totalAmount));
            }
        } catch (NumberFormatException e) {
            paymentStatusLabel.setText("Invalid Amount!");
            paymentStatusLabel.setStyle("-fx-text-fill: #e74c3c;");
            paymentProcessed = false;
            showAlert("Error", "Please enter a valid payment amount.");
        }
    }


    private boolean savePaymentToDatabase(double paidAmount) {
        String transactionId = UUID.randomUUID().toString();

        int customerId = CurrentUser.isLoggedIn() ? CurrentUser.getId() : 0;
        int movieId = CurrentBooking.getMovieId();
        int showtimeId = CurrentBooking.getShowtimeId();
        List<String> seats = CurrentBooking.getSelectedSeats();
        if (customerId <= 0 || movieId <= 0 || showtimeId <= 0 || seats == null || seats.isEmpty()) {
            showAlert("Error", "Booking details are incomplete. Please log in and select a movie, showtime and seats again.");
            return false;
        }
        double finalAmount = Math.max(0, totalAmount);

        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            connection.setAutoCommit(false);

            String bookingSql = "insert into bookings (customer_id, movie_id, showtime_id, total_price, booking_date, payment_status) " +
                    "values (?, ?, ?, ?, NOW(), 'PAID')";
            int bookingId;
            PreparedStatement bookingStmt = connection.prepareStatement(bookingSql, Statement.RETURN_GENERATED_KEYS);
            bookingStmt.setInt(1, customerId);
            bookingStmt.setInt(2, movieId);
            bookingStmt.setInt(3, showtimeId);
            bookingStmt.setDouble(4, finalAmount);

            if (bookingStmt.executeUpdate() == 0) {
                throw new SQLException("Booking insert failed");
            }

            ResultSet keys = bookingStmt.getGeneratedKeys();
            if (!keys.next()) throw new SQLException("No booking ID returned");
            bookingId = keys.getInt(1);
            CurrentBooking.setBookingId(bookingId);

            if (!seats.isEmpty()) {
                String seatSql = "insert into booking_seats (booking_id, seat_number) values (?, ?)";
                PreparedStatement seatStmt = connection.prepareStatement(seatSql);
                for (String seat : seats) {
                    seatStmt.setInt(1, bookingId);
                    seatStmt.setString(2, seat != null && !seat.isEmpty() ? seat : "nai");
                    seatStmt.addBatch();
                }
                seatStmt.executeBatch();
            }


            String paymentSql = "insert into payments (booking_id, amount, payment_method, transaction_id, payment_date) " +
                    "values (?, ?, ?, ?, NOW())";
            PreparedStatement paymentStmt = connection.prepareStatement(paymentSql);
            paymentStmt.setInt(1, bookingId);
            paymentStmt.setDouble(2, finalAmount);
            paymentStmt.setString(3, "Cash");
            paymentStmt.setString(4, transactionId != null ? transactionId : "nai");
            paymentStmt.executeUpdate();

            saveToBookingHistory(connection, bookingId, finalAmount);
            connection.commit();

            CurrentBooking.setPaymentMethod("Cash");
            CurrentBooking.setTransactionId(transactionId);
            return true;

        } catch (SQLException e) {
            if (connection != null) {
                try { connection.rollback(); } catch (SQLException ignored) {}
            }
            CurrentBooking.setBookingId(0);
            e.printStackTrace();
            showAlert("Error", "Failed to save payment: " + e.getMessage());
            return false;
        } finally {
            if (connection != null) {
                try { connection.setAutoCommit(true); connection.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @FXML
    private void generateTicket() {
        if (!paymentProcessed) {
            showAlert("Error", "Please process payment first before generating ticket.");
            return;
        }
        HelloApplication.changeScene("ticketConfirm.fxml");
    }

    @FXML
    private void backToBooking() {
        if (paymentProcessed) {
            showAlert("Info", "Payment is already completed. Please generate your ticket.");
            return;
        }
        HelloApplication.changeScene("booking.fxml");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    private void saveToBookingHistory(Connection connection, int bookingId, double finalAmount) throws SQLException {
        String sql = "insert into booking_history (booking_id, customer_id, movie_title, showtime_date, " +
                "seat_numbers, total_price, payment_method, booking_date, payment_status) " +
                "values (?, ?, ?, ?, ?, ?, ?, NOW(), 'PAID')";

        {
            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1, bookingId);
            stmt.setInt(2, CurrentUser.getId());
            stmt.setString(3, CurrentBooking.getMovieTitle());
            stmt.setDate(4, Date.valueOf(CurrentBooking.getShowDate()));
            stmt.setString(5, String.join(", ", CurrentBooking.getSelectedSeats()));
            stmt.setDouble(6, finalAmount);
            stmt.setString(7, "Cash");

            stmt.executeUpdate();
        }
    }

    @FXML
    public void availableCoupon()
    {
      if (paymentProcessed) {
          showAlert("Info", "Payment is already completed for this booking.");
          return;
      }
      HelloApplication.changeScene("showCoupon.fxml");
    }
}

