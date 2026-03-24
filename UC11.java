import java.util.LinkedList;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;

/**
 * UC11 - Concurrent Booking Simulation
 * Demonstrates concurrent booking requests using multiple threads,
 * shared booking queue, synchronized access, and thread-safe inventory updates.
 *
 * @author Devika Rajan
 * @version 1.0
 */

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
}

// Shared Booking Queue
class BookingQueue {
    private Queue<Reservation> queue;

    public BookingQueue() {
        queue = new LinkedList<>();
    }

    // Synchronized add to shared queue
    public synchronized void addBookingRequest(Reservation reservation) {
        queue.offer(reservation);
        System.out.println("Booking request added: " + reservation.getReservationId() + " by " + reservation.getGuestName());
    }

    // Synchronized retrieval from shared queue
    public synchronized Reservation getNextBookingRequest() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }
}

// Shared Inventory Service
class InventoryService {
    private Map<String, Integer> roomInventory;

    public InventoryService() {
        roomInventory = new HashMap<>();
        roomInventory.put("Standard Room", 2);
        roomInventory.put("Deluxe Room", 1);
        roomInventory.put("Suite Room", 1);
    }

    // Critical section: synchronized allocation
    public synchronized boolean allocateRoom(String roomType, String guestName) {
        int available = roomInventory.getOrDefault(roomType, 0);

        if (available > 0) {
            roomInventory.put(roomType, available - 1);
            System.out.println(Thread.currentThread().getName() + " -> Booking SUCCESS for " + guestName
                    + " | Room Type: " + roomType + " | Remaining: " + (available - 1));
            return true;
        } else {
            System.out.println(Thread.currentThread().getName() + " -> Booking FAILED for " + guestName
                    + " | Room Type: " + roomType + " | No rooms available");
            return false;
        }
    }

    public synchronized void displayInventory() {
        System.out.println("\n========== FINAL INVENTORY ==========");
        for (Map.Entry<String, Integer> entry : roomInventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// Concurrent Booking Processor (Thread)
class BookingProcessor extends Thread {
    private BookingQueue bookingQueue;
    private InventoryService inventoryService;

    public BookingProcessor(String threadName, BookingQueue bookingQueue, InventoryService inventoryService) {
        super(threadName);
        this.bookingQueue = bookingQueue;
        this.inventoryService = inventoryService;
    }

    @Override
    public void run() {
        while (true) {
            Reservation reservation;

            // Synchronized retrieval from shared queue
            synchronized (bookingQueue) {
                if (bookingQueue.isEmpty()) {
                    break;
                }
                reservation = bookingQueue.getNextBookingRequest();
            }

            if (reservation != null) {
                // Simulate concurrent processing delay
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    System.out.println(getName() + " interrupted.");
                }

                // Critical section handled inside synchronized inventory method
                inventoryService.allocateRoom(reservation.getRoomType(), reservation.getGuestName());
            }
        }
    }
}

// Main class
public class UC11 {
    public static void main(String[] args) {

        System.out.println("==============================================================");
        System.out.println("        Book My Stay - Concurrent Booking Simulation          ");
        System.out.println("==============================================================");

        // Shared resources
        BookingQueue bookingQueue = new BookingQueue();
        InventoryService inventoryService = new InventoryService();

        // Simulate multiple guests submitting requests at same time
        bookingQueue.addBookingRequest(new Reservation("RES501", "Devika", "Standard Room"));
        bookingQueue.addBookingRequest(new Reservation("RES502", "Rahul", "Standard Room"));
        bookingQueue.addBookingRequest(new Reservation("RES503", "Priya", "Standard Room")); // should fail
        bookingQueue.addBookingRequest(new Reservation("RES504", "Arun", "Deluxe Room"));
        bookingQueue.addBookingRequest(new Reservation("RES505", "Sneha", "Deluxe Room")); // should fail
        bookingQueue.addBookingRequest(new Reservation("RES506", "Kiran", "Suite Room"));

        // Multiple concurrent processors (threads)
        BookingProcessor processor1 = new BookingProcessor("Thread-1", bookingQueue, inventoryService);
        BookingProcessor processor2 = new BookingProcessor("Thread-2", bookingQueue, inventoryService);
        BookingProcessor processor3 = new BookingProcessor("Thread-3", bookingQueue, inventoryService);

        // Start concurrent execution
        processor1.start();
        processor2.start();
        processor3.start();

        // Wait for all threads to finish
        try {
            processor1.join();
            processor2.join();
            processor3.join();
        } catch (InterruptedException e) {
            System.out.println("Main thread interrupted.");
        }

        // Final consistent inventory state
        inventoryService.displayInventory();

        System.out.println("\nConcurrent booking simulation completed successfully.");
        System.out.println("System state remained consistent under multi-threaded execution.");
    }
}