public abstract class Vehicle {
    private String ownerName;
    private String vehicleNumber;

    public Vehicle(String ownerName, String vehicleNumber) {
        this.ownerName = ownerName;
        this.vehicleNumber = vehicleNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public abstract double calculateFee(int hours);

    public void displayDetails() {
        System.out.println("Owner Name    : " + ownerName);
        System.out.println("Vehicle Number: " + vehicleNumber);
        System.out.println("Vehicle Type  : " + getClass().getSimpleName());
    }
}
