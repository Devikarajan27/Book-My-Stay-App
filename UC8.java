import java.util.ArrayList;
import java.util.List;

/**
 * UC8 - Booking History & Reporting
 * Demonstrates historical tracking of confirmed bookings
 * and generation of reports without external storage.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Reservation class
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;
    private double bookingAmount;

    public Reservation(String reservationId, String guestName, String roomType, double bookingAmount) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.bookingAmount = bookingAmount;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public double getBookingAmount() {
        return bookingAmount;
    }

    public void displayReservation() {
        System.out.println("Reservation ID : " + reservationId);
        System.out.println("Guest Name     : " + guestName);
        System.out.println("Room Type      : " + roomType);
        System.out.println("Booking Amount : ₹" + bookingAmount);
        System.out.println("----------------------------------------");
    }
}

// Booking History class (stores confirmed reservations)
class BookingHistory {
    private List<Reservation> confirmedBookings;

    public BookingHistory() {
        confirmedBookings = new ArrayList<>();
    }

    // Add confirmed booking to history
    public void addConfirmedBooking(Reservation reservation) {
        confirmedBookings.add(reservation);
        System.out.println("Booking added to history: " + reservation.getReservationId());
    }

    // Retrieve all bookings (read-only style access)
    public List<Reservation> getConfirmedBookings() {
        return confirmedBookings;
    }

    // Display booking history
    public void displayBookingHistory() {
        System.out.println("\n========== BOOKING HISTORY ==========");

        if (confirmedBookings.isEmpty()) {
            System.out.println("No confirmed bookings available.");
            return;
        }

        for (Reservation reservation : confirmedBookings) {
            reservation.displayReservation();
        }
    }
}

// Booking Report Service class
class BookingReportService {

    // Generate summary report without modifying history
    public void generateSummaryReport(List<Reservation> bookings) {
        System.out.println("\n========== BOOKING SUMMARY REPORT ==========");

        if (bookings.isEmpty()) {
            System.out.println("No bookings available for reporting.");
            return;
        }

        int totalBookings = bookings.size();
        double totalRevenue = 0.0;

        int standardCount = 0;
        int deluxeCount = 0;
        int suiteCount = 0;

        for (Reservation reservation : bookings) {
            totalRevenue += reservation.getBookingAmount();

            String roomType = reservation.getRoomType().toLowerCase();

            if (roomType.contains("standard")) {
                standardCount++;
            } else if (roomType.contains("deluxe")) {
                deluxeCount++;
            } else if (roomType.contains("suite")) {
                suiteCount++;
            }
        }

        System.out.println("Total Confirmed Bookings : " + totalBookings);
        System.out.println("Total Revenue            : ₹" + totalRevenue);
        System.out.println("Standard Room Bookings   : " + standardCount);
        System.out.println("Deluxe Room Bookings     : " + deluxeCount);
        System.out.println("Suite Room Bookings      : " + suiteCount);
        System.out.println("============================================");
    }
}

// Main class
public class UC8 {
    public static void main(String[] args) {

        System.out.println("======================================================");
        System.out.println("       Book My Stay - Booking History & Reporting     ");
        System.out.println("======================================================");

        // Create booking history storage
        BookingHistory bookingHistory = new BookingHistory();

        // Simulate confirmed bookings
        Reservation booking1 = new Reservation("RES201", "Devika", "Standard Room", 2500.0);
        Reservation booking2 = new Reservation("RES202", "Rahul", "Deluxe Room", 4500.0);
        Reservation booking3 = new Reservation("RES203", "Priya", "Suite Room", 7000.0);
        Reservation booking4 = new Reservation("RES204", "Arun", "Deluxe Room", 4500.0);

        // Add confirmed bookings to history in insertion order
        System.out.println("\nAdding confirmed bookings to history...");
        bookingHistory.addConfirmedBooking(booking1);
        bookingHistory.addConfirmedBooking(booking2);
        bookingHistory.addConfirmedBooking(booking3);
        bookingHistory.addConfirmedBooking(booking4);

        // Admin reviews booking history
        bookingHistory.displayBookingHistory();

        // Generate summary report
        BookingReportService reportService = new BookingReportService();
        reportService.generateSummaryReport(bookingHistory.getConfirmedBookings());

        System.out.println("\nReporting completed successfully.");
        System.out.println("Stored booking history remains unchanged.");
    }
}