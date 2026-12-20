public class Scooter extends Vehicle {
    public Scooter(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 20.0;
    }
}
