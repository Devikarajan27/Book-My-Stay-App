/**
 * UC2 - Basic Room Types & Static Availability
 * Demonstrates abstraction, inheritance, polymorphism, and static availability
 * in the Book My Stay App.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Abstract class
abstract class Room {
    protected String roomType;
    protected int numberOfBeds;
    protected String size;
    protected double pricePerNight;

    // Constructor
    public Room(String roomType, int numberOfBeds, String size, double pricePerNight) {
        this.roomType = roomType;
        this.numberOfBeds = numberOfBeds;
        this.size = size;
        this.pricePerNight = pricePerNight;
    }

    // Method to display room details
    public void displayDetails() {
        System.out.println("Room Type       : " + roomType);
        System.out.println("Number of Beds  : " + numberOfBeds);
        System.out.println("Room Size       : " + size);
        System.out.println("Price Per Night : Rs. " + pricePerNight);
    }
}

// Single Room class
class SingleRoom extends Room {
    public SingleRoom() {
        super("Single Room", 1, "Small", 2500.0);
    }
}

// Double Room class
class DoubleRoom extends Room {
    public DoubleRoom() {
        super("Double Room", 2, "Medium", 4000.0);
    }
}

// Suite Room class
class SuiteRoom extends Room {
    public SuiteRoom() {
        super("Suite Room", 3, "Large", 7000.0);
    }
}

// Main class
public class UC2 {
    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("     Book My Stay - Room Availability     ");
        System.out.println("==========================================");

        // Create room objects using polymorphism
        Room singleRoom = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suiteRoom = new SuiteRoom();

        // Static availability variables
        int singleRoomAvailability = 5;
        int doubleRoomAvailability = 3;
        int suiteRoomAvailability = 2;

        // Display Single Room details
        System.out.println("\n--- Single Room Details ---");
        singleRoom.displayDetails();
        System.out.println("Availability    : " + singleRoomAvailability + " rooms");

        // Display Double Room details
        System.out.println("\n--- Double Room Details ---");
        doubleRoom.displayDetails();
        System.out.println("Availability    : " + doubleRoomAvailability + " rooms");

        // Display Suite Room details
        System.out.println("\n--- Suite Room Details ---");
        suiteRoom.displayDetails();
        System.out.println("Availability    : " + suiteRoomAvailability + " rooms");

        System.out.println("\nApplication terminated successfully.");
    }
}