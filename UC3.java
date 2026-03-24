import java.util.HashMap;
import java.util.Map;

/**
 * UC3 - Centralized Room Inventory Management
 * Demonstrates centralized room availability management using HashMap.
 *
 * @author Devika Rajan
 * @version 1.0
 */
class RoomInventory {
    private HashMap<String, Integer> inventory;

    // Constructor initializes room availability
    public RoomInventory() {
        inventory = new HashMap<>();
        inventory.put("Single Room", 5);
        inventory.put("Double Room", 3);
        inventory.put("Suite Room", 2);
    }

    // Method to get availability of a room type
    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    // Method to update availability of a room type
    public void updateAvailability(String roomType, int newCount) {
        inventory.put(roomType, newCount);
    }

    // Method to display all inventory
    public void displayInventory() {
        System.out.println("\n===== Current Room Inventory =====");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue() + " rooms available");
        }
    }
}

public class UC3 {
    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println("  Book My Stay - Centralized Room Inventory   ");
        System.out.println("==============================================");

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Display initial inventory
        inventory.displayInventory();

        // Retrieve availability
        System.out.println("\nAvailability of Single Room: " + inventory.getAvailability("Single Room"));
        System.out.println("Availability of Double Room: " + inventory.getAvailability("Double Room"));
        System.out.println("Availability of Suite Room : " + inventory.getAvailability("Suite Room"));

        // Update availability
        System.out.println("\nUpdating room availability...");
        inventory.updateAvailability("Single Room", 4);
        inventory.updateAvailability("Double Room", 2);
        inventory.updateAvailability("Suite Room", 1);

        // Display updated inventory
        inventory.displayInventory();

        System.out.println("\nApplication terminated successfully.");
    }
}