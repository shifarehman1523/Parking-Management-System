public class Bike extends Vehicle {

    public Bike(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 15.0;
    }
}
