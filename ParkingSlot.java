public class ParkingSlot {
    private int slotNumber;
    private Vehicle parkedVehicle;

    public ParkingSlot(int slotNumber) {
        this.slotNumber = slotNumber;
        this.parkedVehicle = null;
    }

    public int getSlotNumber() { return slotNumber; }
    public boolean isAvailable() { return parkedVehicle == null; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }

    public boolean parkVehicle(Vehicle vehicle) {
        if (!isAvailable()) return false;
        parkedVehicle = vehicle;
        return true;
    }

    public Vehicle removeVehicle() {
        Vehicle removed = parkedVehicle;
        parkedVehicle = null;
        return removed;
    }
}
