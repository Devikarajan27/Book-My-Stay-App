import java.util.HashMap;
import java.util.Map;

/**
 * UC4 - Room Search & Availability Check
 * Demonstrates read-only room search using centralized inventory.
 *
 * @author Devika Rajan
 * @version 1.0
 */

// Abstract Room class
abstract class Room {
    protected String roomType;
    protected int numberOfBeds;
    protected String size;
    protected double pricePerNight;

    public Room(String roomType, int numberOfBeds, String size, double pricePerNight) {
        this.roomType = roomType;
        this.numberOfBeds = numberOfBeds;
        this.size = size;
        this.pricePerNight = pricePerNight;
    }

    public String getRoomType() {
        return roomType;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void displayDetails() {
        System.out.println("Room Type       : " + roomType);
        System.out.println("Beds            : " + numberOfBeds);
        System.out.println("Size            : " + size);
        System.out.println("Price Per Night : ₹" + pricePerNight);
    }
}

// Concrete Room classes
class SingleRoom extends Room {
    public SingleRoom() {
        super("Single Room", 1, "Small", 2500.0);
    }
}

class DoubleRoom extends Room {
    public DoubleRoom() {
        super("Double Room", 2, "Medium", 4000.0);
    }
}

class SuiteRoom extends Room {
    public SuiteRoom() {
        super("Suite Room", 3, "Large", 7000.0);
    }
}

// Centralized Inventory class
class RoomInventory {
    private HashMap<String, Integer> inventory;

    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 0); // unavailable
        inventory.put("Suite Room", 2);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    // Optional display method (not modifying state)
    public void displayInventory() {
        System.out.println("\n===== Current Inventory =====");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

// Search Service class (read-only)
class SearchService {
    private RoomInventory inventory;

    public SearchService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void searchAvailableRooms(Room[] rooms) {
        System.out.println("\n===== Available Room Search Results =====");

        boolean found = false;

        for (Room room : rooms) {
            int availableCount = inventory.getAvailability(room.getRoomType());

            // Show only available rooms
            if (availableCount > 0) {
                found = true;
                room.displayDetails();
                System.out.println("Available Rooms : " + availableCount);
                System.out.println("--------------------------------------");
            }
        }

        if (!found) {
            System.out.println("No rooms are currently available.");
        }
    }
}

// Main class
public class UC4 {
    public static void main(String[] args) {

        System.out.println("================================================");
        System.out.println("     Book My Stay - Room Search Service         ");
        System.out.println("================================================");

        // Step 1: Initialize centralized inventory
        RoomInventory inventory = new RoomInventory();

        // Step 2: Create room domain objects
        Room[] rooms = {
            new SingleRoom(),
            new DoubleRoom(),
            new SuiteRoom()
        };

        // Step 3: Create search service
        SearchService searchService = new SearchService(inventory);

        // Step 4: Guest performs read-only search
        searchService.searchAvailableRooms(rooms);

        // Step 5: Verify inventory is unchanged
        System.out.println("\nInventory remains unchanged after search.");
        inventory.displayInventory();

        System.out.println("\nApplication terminated successfully.");
    }
}