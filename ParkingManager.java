import java.util.ArrayList;

public class ParkingManager {
    private ArrayList<ParkingSlot> slots;

    public ParkingManager(int totalSlots) {
        slots = new ArrayList<ParkingSlot>();

        for (int i = 1; i <= totalSlots; i++) {
            slots.add(new ParkingSlot(i));
        }
    }

    public boolean parkVehicle(Vehicle vehicle) {
        for (ParkingSlot slot : slots) {
            if (slot.isAvailable()) {
                slot.parkVehicle(vehicle);
                System.out.println("Vehicle parked successfully.");
                System.out.println("Allocated Slot: " + slot.getSlotNumber());
                return true;
            }
        }

        System.out.println("Sorry, no parking slots are available.");
        return false;
    }

    public void viewParkedVehicles() {
        boolean found = false;

        System.out.println("\n----- PARKED VEHICLES -----");

        for (ParkingSlot slot : slots) {
            if (!slot.isAvailable()) {
                found = true;
                System.out.println("\nParking Slot: " + slot.getSlotNumber());
                slot.getParkedVehicle().displayDetails();
            }
        }

        if (!found) {
            System.out.println("No vehicles are currently parked.");
        }
    }

    public Vehicle removeVehicle(String vehicleNumber) {
        for (ParkingSlot slot : slots) {
            if (!slot.isAvailable()) {
                Vehicle vehicle = slot.getParkedVehicle();

                if (vehicle.getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                    slot.removeVehicle();
                    return vehicle;
                }
            }
        }

        return null;
    }

    public void viewParkingSlots() {
        int available = 0;
        int occupied = 0;

        System.out.println("\n----- PARKING SLOT STATUS -----");

        for (ParkingSlot slot : slots) {
            if (slot.isAvailable()) {
                System.out.println("Slot " + slot.getSlotNumber() + ": Available");
                available++;
            } else {
                System.out.println("Slot " + slot.getSlotNumber() + ": Occupied");
                occupied++;
            }
        }

        System.out.println("\nTotal Slots    : " + slots.size());
        System.out.println("Available Slots: " + available);
        System.out.println("Occupied Slots : " + occupied);
    }
}
