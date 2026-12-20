public class Van extends Vehicle {
    public Van(String ownerName, String vehicleNumber) {
        super(ownerName, vehicleNumber);
    }

    @Override
    public double calculateFee(int hours) {
        return hours * 60.0;
    }
}
