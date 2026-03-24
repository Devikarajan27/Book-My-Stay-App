import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UC7 - Add-On Service Selection
 * Demonstrates optional service selection for reservations
 * without affecting core booking or inventory logic.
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

    public void displayReservation() {
        System.out.println("Reservation ID : " + reservationId);
        System.out.println("Guest Name     : " + guestName);
        System.out.println("Room Type      : " + roomType);
    }
}

// Add-On Service class
class AddOnService {
    private String serviceName;
    private double serviceCost;

    public AddOnService(String serviceName, double serviceCost) {
        this.serviceName = serviceName;
        this.serviceCost = serviceCost;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getServiceCost() {
        return serviceCost;
    }

    public void displayService() {
        System.out.println("Service Name : " + serviceName + " | Cost : ₹" + serviceCost);
    }
}

// Add-On Service Manager
class AddOnServiceManager {
    private Map<String, List<AddOnService>> reservationServicesMap;

    public AddOnServiceManager() {
        reservationServicesMap = new HashMap<>();
    }

    // Add service to reservation
    public void addService(String reservationId, AddOnService service) {
        reservationServicesMap.putIfAbsent(reservationId, new ArrayList<>());
        reservationServicesMap.get(reservationId).add(service);

        System.out.println("Added service '" + service.getServiceName() + "' to Reservation ID " + reservationId);
    }

    // Display services for a reservation
    public void displayServices(String reservationId) {
        System.out.println("\n===== Selected Add-On Services for Reservation " + reservationId + " =====");

        List<AddOnService> services = reservationServicesMap.get(reservationId);

        if (services == null || services.isEmpty()) {
            System.out.println("No add-on services selected.");
            return;
        }

        for (AddOnService service : services) {
            service.displayService();
        }
    }

    // Calculate total additional cost
    public double calculateTotalAdditionalCost(String reservationId) {
        double total = 0.0;

        List<AddOnService> services = reservationServicesMap.get(reservationId);

        if (services != null) {
            for (AddOnService service : services) {
                total += service.getServiceCost();
            }
        }

        return total;
    }
}

// Main class
public class UC7 {
    public static void main(String[] args) {

        System.out.println("======================================================");
        System.out.println("       Book My Stay - Add-On Service Selection        ");
        System.out.println("======================================================");

        // Existing reservation (already confirmed)
        Reservation reservation = new Reservation("RES101", "Devika", "Suite Room");

        System.out.println("\n===== Existing Reservation Details =====");
        reservation.displayReservation();

        // Create add-on service manager
        AddOnServiceManager serviceManager = new AddOnServiceManager();

        // Guest selects optional services
        AddOnService breakfast = new AddOnService("Breakfast", 500.0);
        AddOnService airportPickup = new AddOnService("Airport Pickup", 1200.0);
        AddOnService spaAccess = new AddOnService("Spa Access", 2000.0);

        // Attach multiple services to the reservation
        System.out.println("\nAdding selected add-on services...");
        serviceManager.addService(reservation.getReservationId(), breakfast);
        serviceManager.addService(reservation.getReservationId(), airportPickup);
        serviceManager.addService(reservation.getReservationId(), spaAccess);

        // Display selected services
        serviceManager.displayServices(reservation.getReservationId());

        // Calculate total additional cost
        double totalAdditionalCost = serviceManager.calculateTotalAdditionalCost(reservation.getReservationId());

        System.out.println("\nTotal Additional Cost for Reservation " + reservation.getReservationId() + " : ₹" + totalAdditionalCost);

        System.out.println("\nCore booking and inventory remain unchanged.");
        System.out.println("Application terminated successfully.");
    }
}