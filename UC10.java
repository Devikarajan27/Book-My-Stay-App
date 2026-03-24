import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * UC10 - Booking Cancellation & Inventory Rollback
 * Demonstrates safe cancellation of confirmed bookings
 * using validation, rollback logic, inventory restoration,
 * and LIFO release tracking with Stack.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Reservation class
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;
    private String allocatedRoomId;
    private boolean isCancelled;

    public Reservation(String reservationId, String guestName, String roomType, String allocatedRoomId) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
        this.allocatedRoomId = allocatedRoomId;
        this.isCancelled = false;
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

    public String getAllocatedRoomId() {
        return allocatedRoomId;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    public void cancelReservation() {
        isCancelled = true;
    }

    public void displayReservation() {
        System.out.println("Reservation ID   : " + reservationId);
        System.out.println("Guest Name       : " + guestName);
        System.out.println("Room Type        : " + roomType);
        System.out.println("Allocated RoomID : " + allocatedRoomId);
        System.out.println("Status           : " + (isCancelled ? "Cancelled" : "Confirmed"));
        System.out.println("--------------------------------------------");
    }
}

// Inventory Service
class InventoryService {
    private Map<String, Integer> roomInventory;

    public InventoryService() {
        roomInventory = new HashMap<>();
        roomInventory.put("Standard Room", 2);
        roomInventory.put("Deluxe Room", 1);
        roomInventory.put("Suite Room", 1);
    }

    public void decrementInventory(String roomType) {
        int available = roomInventory.getOrDefault(roomType, 0);
        roomInventory.put(roomType, available - 1);
    }

    public void incrementInventory(String roomType) {
        int available = roomInventory.getOrDefault(roomType, 0);
        roomInventory.put(roomType, available + 1);
    }

    public void displayInventory() {
        System.out.println("\n========== CURRENT INVENTORY ==========");
        for (Map.Entry<String, Integer> entry : roomInventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Booking History (stores confirmed bookings)
class BookingHistory {
    private Map<String, Reservation> confirmedBookings;

    public BookingHistory() {
        confirmedBookings = new HashMap<>();
    }

    public void addBooking(Reservation reservation) {
        confirmedBookings.put(reservation.getReservationId(), reservation);
    }

    public Reservation getBooking(String reservationId) {
        return confirmedBookings.get(reservationId);
    }

    public void displayAllBookings() {
        System.out.println("\n========== BOOKING HISTORY ==========");
        if (confirmedBookings.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        for (Reservation reservation : confirmedBookings.values()) {
            reservation.displayReservation();
        }
    }
}

// Cancellation Service
class CancellationService {
    private InventoryService inventoryService;
    private BookingHistory bookingHistory;
    private Stack<String> rollbackStack;

    public CancellationService(InventoryService inventoryService, BookingHistory bookingHistory) {
        this.inventoryService = inventoryService;
        this.bookingHistory = bookingHistory;
        this.rollbackStack = new Stack<>();
    }

    public void cancelBooking(String reservationId) {
        System.out.println("\nProcessing cancellation for Reservation ID: " + reservationId);

        // Validate reservation existence
        Reservation reservation = bookingHistory.getBooking(reservationId);

        if (reservation == null) {
            System.out.println("ERROR: Cancellation failed. Reservation does not exist.");
            return;
        }

        // Prevent duplicate cancellation
        if (reservation.isCancelled()) {
            System.out.println("ERROR: Cancellation failed. Reservation is already cancelled.");
            return;
        }

        // Step 1: Record allocated room ID in rollback structure (Stack)
        rollbackStack.push(reservation.getAllocatedRoomId());

        // Step 2: Restore inventory immediately
        inventoryService.incrementInventory(reservation.getRoomType());

        // Step 3: Update booking history status
        reservation.cancelReservation();

        // Step 4: Show released room ID using LIFO rollback behavior
        String releasedRoomId = rollbackStack.pop();

        System.out.println("Cancellation successful!");
        System.out.println("Released Room ID : " + releasedRoomId);
        System.out.println("Inventory restored for room type: " + reservation.getRoomType());
        System.out.println("Booking history updated to reflect cancellation.");
    }
}

// Main class
public class UC10 {
    public static void main(String[] args) {

        System.out.println("==============================================================");
        System.out.println("     Book My Stay - Booking Cancellation & Inventory Rollback ");
        System.out.println("==============================================================");

        // Create services
        InventoryService inventoryService = new InventoryService();
        BookingHistory bookingHistory = new BookingHistory();
        CancellationService cancellationService = new CancellationService(inventoryService, bookingHistory);

        // Simulate confirmed bookings (inventory already allocated)
        Reservation booking1 = new Reservation("RES401", "Devika", "Standard Room", "STD101");
        Reservation booking2 = new Reservation("RES402", "Rahul", "Deluxe Room", "DLX201");

        // Add to booking history
        bookingHistory.addBooking(booking1);
        bookingHistory.addBooking(booking2);

        // Simulate prior allocation reducing inventory
        inventoryService.decrementInventory("Standard Room");
        inventoryService.decrementInventory("Deluxe Room");

        // Show initial state
        inventoryService.displayInventory();
        bookingHistory.displayAllBookings();

        // Valid cancellation
        cancellationService.cancelBooking("RES401");

        // Duplicate cancellation attempt
        cancellationService.cancelBooking("RES401");

        // Invalid cancellation attempt
        cancellationService.cancelBooking("RES999");

        // Show final state
        inventoryService.displayInventory();
        bookingHistory.displayAllBookings();

        System.out.println("\nSystem state restored consistently after cancellation.");
        System.out.println("Application terminated safely.");
    }
}