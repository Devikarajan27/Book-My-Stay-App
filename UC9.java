import java.util.HashMap;
import java.util.Map;

/**
 * UC9 - Error Handling & Validation
 * Demonstrates validation of booking input and system state
 * using custom exceptions and graceful error handling.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Custom Exception for invalid booking scenarios
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// Reservation class
class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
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

    public void displayReservation() {
        System.out.println("Reservation ID : " + reservationId);
        System.out.println("Guest Name     : " + guestName);
        System.out.println("Room Type      : " + roomType);
    }
}

// Inventory Service
class InventoryService {
    private Map<String, Integer> roomInventory;

    public InventoryService() {
        roomInventory = new HashMap<>();

        // Initial room availability
        roomInventory.put("Standard Room", 2);
        roomInventory.put("Deluxe Room", 1);
        roomInventory.put("Suite Room", 0); // Intentionally 0 to test validation
    }

    public boolean isValidRoomType(String roomType) {
        return roomInventory.containsKey(roomType);
    }

    public int getAvailability(String roomType) {
        return roomInventory.getOrDefault(roomType, -1);
    }

    public void decrementInventory(String roomType) throws InvalidBookingException {
        int availableRooms = getAvailability(roomType);

        if (availableRooms <= 0) {
            throw new InvalidBookingException("Booking failed: No available rooms for " + roomType + ".");
        }

        roomInventory.put(roomType, availableRooms - 1);
    }

    public void displayInventory() {
        System.out.println("\n========== CURRENT ROOM INVENTORY ==========");
        for (Map.Entry<String, Integer> entry : roomInventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Invalid Booking Validator
class InvalidBookingValidator {
    private InventoryService inventoryService;

    public InvalidBookingValidator(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public void validateBooking(Reservation reservation) throws InvalidBookingException {

        // Validate guest name
        if (reservation.getGuestName() == null || reservation.getGuestName().trim().isEmpty()) {
            throw new InvalidBookingException("Validation failed: Guest name cannot be empty.");
        }

        // Validate room type
        if (!inventoryService.isValidRoomType(reservation.getRoomType())) {
            throw new InvalidBookingException("Validation failed: Invalid room type '" + reservation.getRoomType() + "'.");
        }

        // Validate room availability
        if (inventoryService.getAvailability(reservation.getRoomType()) <= 0) {
            throw new InvalidBookingException("Validation failed: Requested room type '" + reservation.getRoomType() + "' is not available.");
        }
    }
}

// Booking Service
class BookingService {
    private InventoryService inventoryService;
    private InvalidBookingValidator validator;

    public BookingService(InventoryService inventoryService, InvalidBookingValidator validator) {
        this.inventoryService = inventoryService;
        this.validator = validator;
    }

    public void processBooking(Reservation reservation) {
        System.out.println("\nProcessing booking request for: " + reservation.getGuestName());

        try {
            // Fail-fast validation before any state change
            validator.validateBooking(reservation);

            // Safe inventory update after validation
            inventoryService.decrementInventory(reservation.getRoomType());

            System.out.println("Booking successful!");
            reservation.displayReservation();

        } catch (InvalidBookingException e) {
            // Graceful failure handling
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}

// Main class
public class UC9 {
    public static void main(String[] args) {

        System.out.println("======================================================");
        System.out.println("         Book My Stay - Error Handling & Validation   ");
        System.out.println("======================================================");

        // Create services
        InventoryService inventoryService = new InventoryService();
        InvalidBookingValidator validator = new InvalidBookingValidator(inventoryService);
        BookingService bookingService = new BookingService(inventoryService, validator);

        // Show initial inventory
        inventoryService.displayInventory();

        // Valid booking
        Reservation booking1 = new Reservation("RES301", "Devika", "Standard Room");

        // Invalid room type
        Reservation booking2 = new Reservation("RES302", "Rahul", "Luxury Room");

        // Unavailable room type
        Reservation booking3 = new Reservation("RES303", "Priya", "Suite Room");

        // Empty guest name
        Reservation booking4 = new Reservation("RES304", "", "Deluxe Room");

        // Process all bookings
        bookingService.processBooking(booking1); // should succeed
        bookingService.processBooking(booking2); // invalid room type
        bookingService.processBooking(booking3); // no availability
        bookingService.processBooking(booking4); // empty guest name

        // Show final inventory to prove system remains consistent
        inventoryService.displayInventory();

        System.out.println("\nSystem remained stable after handling errors.");
        System.out.println("Application terminated safely.");
    }
}