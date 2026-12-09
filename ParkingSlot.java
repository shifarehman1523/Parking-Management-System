public class ParkingSlot {
    private int slotNumber;
    private Vehicle parkedVehicle;

    public ParkingSlot(int slotNumber) {
        this.slotNumber = slotNumber;
        this.parkedVehicle = null;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public boolean isAvailable() {
        return parkedVehicle == null;
    }

    public boolean parkVehicle(Vehicle vehicle) {
        if (isAvailable()) {
            parkedVehicle = vehicle;
            return true;
        }
        return false;
    }

    public Vehicle removeVehicle() {
        Vehicle vehicle = parkedVehicle;
        parkedVehicle = null;
        return vehicle;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }
}
