public class Car extends Vehicle {
    public Car(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 50.0;
    }
}
