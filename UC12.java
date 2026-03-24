import java.io.*;
import java.util.*;

/**
 * UC12 - Data Persistence & System Recovery
 * Demonstrates file-based persistence using serialization and deserialization
 * to save and restore booking history and inventory state.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Reservation class (Serializable)
class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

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

    @Override
    public String toString() {
        return "Reservation ID: " + reservationId + ", Guest: " + guestName + ", Room Type: " + roomType;
    }
}

// System state class (Serializable)
class SystemState implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Integer> inventory;
    private List<Reservation> bookingHistory;

    public SystemState(Map<String, Integer> inventory, List<Reservation> bookingHistory) {
        this.inventory = inventory;
        this.bookingHistory = bookingHistory;
    }

    public Map<String, Integer> getInventory() {
        return inventory;
    }

    public List<Reservation> getBookingHistory() {
        return bookingHistory;
    }
}

// Persistence Service
class PersistenceService {
    private static final String FILE_NAME = "bookmystay_state.dat";

    // Save system state to file
    public void saveState(SystemState state) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(state);
            System.out.println("\nSystem state saved successfully to file: " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("\nError while saving system state: " + e.getMessage());
        }
    }

    // Load system state from file
    public SystemState loadState() {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("\nPersistence file not found. Starting with fresh system state.");
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            SystemState state = (SystemState) ois.readObject();
            System.out.println("\nSystem state loaded successfully from file: " + FILE_NAME);
            return state;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("\nPersistence file is missing/corrupted. Starting with safe default state.");
            return null;
        }
    }
}

// Booking System
class BookingSystem {
    private Map<String, Integer> inventory;
    private List<Reservation> bookingHistory;

    public BookingSystem() {
        inventory = new HashMap<>();
        bookingHistory = new ArrayList<>();
        initializeDefaultInventory();
    }

    // Default inventory
    private void initializeDefaultInventory() {
        inventory.put("Standard Room", 3);
        inventory.put("Deluxe Room", 2);
        inventory.put("Suite Room", 1);
    }

    // Restore from persisted state
    public void restoreState(SystemState state) {
        if (state != null) {
            inventory = state.getInventory();
            bookingHistory = state.getBookingHistory();
            System.out.println("System state restored into memory successfully.");
        }
    }

    // Add booking
    public void addBooking(String reservationId, String guestName, String roomType) {
        int available = inventory.getOrDefault(roomType, 0);

        if (available > 0) {
            Reservation reservation = new Reservation(reservationId, guestName, roomType);
            bookingHistory.add(reservation);
            inventory.put(roomType, available - 1);

            System.out.println("Booking confirmed -> " + reservation);
        } else {
            System.out.println("Booking failed for " + guestName + " (" + roomType + " not available)");
        }
    }

    // Display inventory
    public void displayInventory() {
        System.out.println("\n========== CURRENT INVENTORY ==========");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }

    // Display booking history
    public void displayBookingHistory() {
        System.out.println("\n========== BOOKING HISTORY ==========");
        if (bookingHistory.isEmpty()) {
            System.out.println("No bookings found.");
        } else {
            for (Reservation reservation : bookingHistory) {
                System.out.println(reservation);
            }
        }
    }

    // Get current state snapshot
    public SystemState getCurrentState() {
        return new SystemState(inventory, bookingHistory);
    }
}

// Main class
public class UC12 {
    public static void main(String[] args) {

        System.out.println("==============================================================");
        System.out.println("       Book My Stay - Data Persistence & System Recovery      ");
        System.out.println("==============================================================");

        PersistenceService persistenceService = new PersistenceService();

        // System startup
        BookingSystem bookingSystem = new BookingSystem();

        // Try to recover persisted state
        SystemState recoveredState = persistenceService.loadState();
        bookingSystem.restoreState(recoveredState);

        // Display recovered state
        bookingSystem.displayInventory();
        bookingSystem.displayBookingHistory();

        // Simulate new operations after startup
        System.out.println("\n--- New Bookings After Startup ---");
        bookingSystem.addBooking("RES601", "Devika", "Standard Room");
        bookingSystem.addBooking("RES602", "Rahul", "Deluxe Room");
        bookingSystem.addBooking("RES603", "Priya", "Suite Room");

        // Display updated state before shutdown
        bookingSystem.displayInventory();
        bookingSystem.displayBookingHistory();

        // System shutdown -> save state
        System.out.println("\n--- System Shutdown: Saving State ---");
        persistenceService.saveState(bookingSystem.getCurrentState());

        System.out.println("\nApplication can restart later and recover the last saved state safely.");
    }
}