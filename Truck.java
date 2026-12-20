public class Truck extends Vehicle {
    public Truck(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 120.0;
    }
}
