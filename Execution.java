import java.util.Scanner;

public class Execution {

    public static int readNumber(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ParkingManager manager = new ParkingManager(10);

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("     PARKING MANAGEMENT SYSTEM");
            System.out.println("================================");
            System.out.println("1. Park a Vehicle");
            System.out.println("2. View Parked Vehicles");
            System.out.println("3. Remove Vehicle and Calculate Fee");
            System.out.println("4. View Parking Slot Status");
            System.out.println("5. Exit");
            System.out.println("================================");

            choice = readNumber(scanner, "Enter your choice: ");

            switch (choice) {
                case 1:
                    System.out.println("\nSelect Vehicle Type:");
                    System.out.println("1. Car");
                    System.out.println("2. Bike");

                    int type = readNumber(scanner, "Enter vehicle type: ");

                    if (type != 1 && type != 2) {
                        System.out.println("Invalid vehicle type.");
                        break;
                    }

                    System.out.print("Enter owner name: ");
                    String ownerName = scanner.nextLine();

                    System.out.print("Enter vehicle number: ");
                    String vehicleNumber = scanner.nextLine();

                    if (ownerName.trim().isEmpty() || vehicleNumber.trim().isEmpty()) {
                        System.out.println("Name and vehicle number cannot be empty.");
                        break;
                    }

                    Vehicle vehicle;

                    if (type == 1) {
                        vehicle = new Car(ownerName, vehicleNumber);
                    } else {
                        vehicle = new Bike(ownerName, vehicleNumber);
                    }

                    manager.parkVehicle(vehicle);
                    break;

                case 2:
                    manager.viewParkedVehicles();
                    break;

                case 3:
                    System.out.print("Enter vehicle number to remove: ");
                    String searchNumber = scanner.nextLine();

                    Vehicle removedVehicle = manager.removeVehicle(searchNumber);

                    if (removedVehicle == null) {
                        System.out.println("Vehicle not found in the parking area.");
                    } else {
                        int hours;

                        do {
                            hours = readNumber(scanner, "Enter total parking hours: ");

                            if (hours <= 0) {
                                System.out.println("Hours must be greater than zero.");
                            }
                        } while (hours <= 0);

                        double fee = removedVehicle.calculateFee(hours);

                        System.out.println("\n--------- PARKING BILL ---------");
                        removedVehicle.displayDetails();
                        System.out.println("Parking Hours: " + hours);
                        System.out.println("Total Fee    : Rs. " + fee);
                        System.out.println("Vehicle removed successfully.");
                        System.out.println("--------------------------------");
                    }
                    break;

                case 4:
                    manager.viewParkingSlots();
                    break;

                case 5:
                    System.out.println("Thank you for using Parking Management System.");
                    break;

                default:
                    System.out.println("Invalid choice. Please select 1 to 5.");
            }

        } while (choice != 5);

        scanner.close();
    }
}
