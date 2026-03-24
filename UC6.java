import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * UC6 - Reservation Confirmation & Room Allocation
 * Demonstrates FIFO booking processing, unique room allocation,
 * inventory synchronization, and double-booking prevention.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Reservation class
class Reservation {
    private String guestName;
    private String roomType;
    private int numberOfRooms;

    public Reservation(String guestName, String roomType, int numberOfRooms) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.numberOfRooms = numberOfRooms;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getNumberOfRooms() {
        return numberOfRooms;
    }
}

// Booking Request Queue
class BookingRequestQueue {
    private Queue<Reservation> requestQueue;

    public BookingRequestQueue() {
        requestQueue = new LinkedList<>();
    }

    public void addRequest(Reservation reservation) {
        requestQueue.offer(reservation);
    }

    public Reservation getNextRequest() {
        return requestQueue.poll(); // FIFO
    }

    public boolean isEmpty() {
        return requestQueue.isEmpty();
    }
}

// Inventory Service
class RoomInventory {
    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 2);
        inventory.put("Suite Room", 1);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    public void decrementAvailability(String roomType) {
        int current = inventory.getOrDefault(roomType, 0);
        if (current > 0) {
            inventory.put(roomType, current - 1);
        }
    }

    public void displayInventory() {
        System.out.println("\n===== Current Inventory Status =====");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

// Booking Service
class BookingService {
    private RoomInventory inventory;
    private Set<String> allocatedRoomIds; // prevents duplicate room IDs
    private HashMap<String, Set<String>> allocatedRoomsByType; // room type -> assigned room IDs
    private HashMap<String, Integer> roomCounters; // for unique room ID generation

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
        this.allocatedRoomIds = new HashSet<>();
        this.allocatedRoomsByType = new HashMap<>();
        this.roomCounters = new HashMap<>();

        allocatedRoomsByType.put("Single Room", new HashSet<>());
        allocatedRoomsByType.put("Double Room", new HashSet<>());
        allocatedRoomsByType.put("Suite Room", new HashSet<>());

        roomCounters.put("Single Room", 1);
        roomCounters.put("Double Room", 1);
        roomCounters.put("Suite Room", 1);
    }

    // Generate unique room ID
    private String generateRoomId(String roomType) {
        String prefix;

        if (roomType.equals("Single Room")) {
            prefix = "SR";
        } else if (roomType.equals("Double Room")) {
            prefix = "DR";
        } else {
            prefix = "SU";
        }

        int count = roomCounters.get(roomType);
        String roomId = prefix + count;

        // Ensure uniqueness
        while (allocatedRoomIds.contains(roomId)) {
            count++;
            roomId = prefix + count;
        }

        roomCounters.put(roomType, count + 1);
        return roomId;
    }

    // Confirm reservation and allocate room(s)
    public void processBookingRequest(Reservation reservation) {
        String roomType = reservation.getRoomType();
        int requestedRooms = reservation.getNumberOfRooms();

        System.out.println("\nProcessing reservation for: " + reservation.getGuestName());
        System.out.println("Requested Room Type : " + roomType);
        System.out.println("Rooms Requested     : " + requestedRooms);

        // Check enough availability
        if (inventory.getAvailability(roomType) >= requestedRooms) {

            for (int i = 0; i < requestedRooms; i++) {
                // Generate unique room ID
                String roomId = generateRoomId(roomType);

                // Prevent reuse
                if (!allocatedRoomIds.contains(roomId)) {
                    // Record allocated room ID
                    allocatedRoomIds.add(roomId);
                    allocatedRoomsByType.get(roomType).add(roomId);

                    // Update inventory immediately
                    inventory.decrementAvailability(roomType);

                    System.out.println("Allocated Room ID   : " + roomId);
                }
            }

            System.out.println("Reservation confirmed for " + reservation.getGuestName() + "!");
        } else {
            System.out.println("Reservation failed for " + reservation.getGuestName() + 
                               " - Not enough rooms available.");
        }
    }

    // Display allocated room IDs by type
    public void displayAllocatedRooms() {
        System.out.println("\n===== Allocated Room IDs by Room Type =====");
        for (Map.Entry<String, Set<String>> entry : allocatedRoomsByType.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Main class
public class UC6 {
    public static void main(String[] args) {

        System.out.println("==========================================================");
        System.out.println("  Book My Stay - Reservation Confirmation & Allocation    ");
        System.out.println("==========================================================");

        // Step 1: Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Step 2: Initialize booking request queue
        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        // Step 3: Add booking requests in FIFO order
        bookingQueue.addRequest(new Reservation("Devika", "Single Room", 1));
        bookingQueue.addRequest(new Reservation("Rahul", "Double Room", 1));
        bookingQueue.addRequest(new Reservation("Ananya", "Suite Room", 1));
        bookingQueue.addRequest(new Reservation("Kiran", "Single Room", 1));
        bookingQueue.addRequest(new Reservation("Meena", "Suite Room", 1)); // may fail

        // Step 4: Initialize booking service
        BookingService bookingService = new BookingService(inventory);

        // Step 5: Process requests in FIFO order
        while (!bookingQueue.isEmpty()) {
            Reservation request = bookingQueue.getNextRequest();
            bookingService.processBookingRequest(request);
        }

        // Step 6: Show final allocation and inventory
        bookingService.displayAllocatedRooms();
        inventory.displayInventory();

        System.out.println("\nApplication terminated successfully.");
    }
}