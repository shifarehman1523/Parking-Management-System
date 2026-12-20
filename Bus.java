public class Bus extends Vehicle {
    public Bus(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 100.0;
    }
}
