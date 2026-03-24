import java.util.LinkedList;
import java.util.Queue;

/**
 * UC5 - Booking Request Queue
 * Demonstrates handling multiple booking requests fairly using FIFO Queue.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Reservation class represents a guest's booking request
class Reservation {
    private String guestName;
    private String roomType;
    private int numberOfRooms;

    // Constructor
    public Reservation(String guestName, String roomType, int numberOfRooms) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.numberOfRooms = numberOfRooms;
    }

    // Display reservation details
    public void displayReservation() {
        System.out.println("Guest Name      : " + guestName);
        System.out.println("Requested Room  : " + roomType);
        System.out.println("Rooms Requested : " + numberOfRooms);
    }
}

// Booking Request Queue class
class BookingRequestQueue {
    private Queue<Reservation> requestQueue;

    // Constructor initializes queue
    public BookingRequestQueue() {
        requestQueue = new LinkedList<>();
    }

    // Add booking request to queue
    public void addRequest(Reservation reservation) {
        requestQueue.offer(reservation);
        System.out.println("Booking request added to queue.");
    }

    // Display all queued requests in arrival order
    public void displayQueuedRequests() {
        System.out.println("\n===== Current Booking Request Queue =====");

        if (requestQueue.isEmpty()) {
            System.out.println("No booking requests in queue.");
            return;
        }

        int position = 1;
        for (Reservation reservation : requestQueue) {
            System.out.println("\nRequest Position : " + position);
            reservation.displayReservation();
            position++;
        }
    }
}

// Main class
public class UC5 {
    public static void main(String[] args) {

        System.out.println("================================================");
        System.out.println("      Book My Stay - Booking Request Queue      ");
        System.out.println("================================================");

        // Initialize booking request queue
        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        // Guest submits booking requests
        Reservation request1 = new Reservation("Devika", "Single Room", 1);
        Reservation request2 = new Reservation("Rahul", "Double Room", 1);
        Reservation request3 = new Reservation("Ananya", "Suite Room", 1);

        // Add requests in arrival order
        System.out.println("\nAdding booking requests...");
        bookingQueue.addRequest(request1);
        bookingQueue.addRequest(request2);
        bookingQueue.addRequest(request3);

        // Display queued requests (FIFO order preserved)
        bookingQueue.displayQueuedRequests();

        System.out.println("\nNo inventory update or room allocation is performed at this stage.");
        System.out.println("Requests are prepared for later processing.");

        System.out.println("\nApplication terminated successfully.");
    }
}