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
        if (findVehicle(vehicle.getVehicleNumber()) != null) return false;
        for (ParkingSlot slot : slots) {
            if (slot.isAvailable()) {
                slot.parkVehicle(vehicle);
                return true;
            }
        }
        return false;
    }

    public Vehicle findVehicle(String vehicleNumber) {
        for (ParkingSlot slot : slots) {
            if (!slot.isAvailable() && slot.getParkedVehicle().getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                return slot.getParkedVehicle();
            }
        }
        return null;
    }

    public int findSlotNumber(String vehicleNumber) {
        for (ParkingSlot slot : slots) {
            if (!slot.isAvailable() && slot.getParkedVehicle().getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                return slot.getSlotNumber();
            }
        }
        return -1;
    }

    public Vehicle removeVehicle(String vehicleNumber) {
        for (ParkingSlot slot : slots) {
            if (!slot.isAvailable() && slot.getParkedVehicle().getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                return slot.removeVehicle();
            }
        }
        return null;
    }

    public ArrayList<ParkingSlot> getSlots() { return slots; }

    public int getAvailableCount() {
        int count = 0;
        for (ParkingSlot slot : slots) if (slot.isAvailable()) count++;
        return count;
    }

    public int getOccupiedCount() { return slots.size() - getAvailableCount(); }
}
