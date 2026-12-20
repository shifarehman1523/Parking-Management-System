public class AutoRickshaw extends Vehicle {
    public AutoRickshaw(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 35.0;
    }
}
