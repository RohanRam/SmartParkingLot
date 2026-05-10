import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ParkingLot parkingLot = new ParkingLot(5, 5, 2); 
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("\n\n \n\n  === Smart Parking System ===");
        
        while (true) {
            System.out.println("\n1. Park Vehicle");
            System.out.println("2. Exit Vehicle");
            System.out.println("3. View Status");
            System.out.println("4. Revenue Report");
            System.out.println("5. Change Pricing Strategy");
            System.out.println("6. Exit System");
            System.out.print("Enter choice: ");
            
            String choiceStr = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter vehicle type (Car/Bike/Truck): ");
                    String type = scanner.nextLine().toUpperCase();
                    System.out.print("Enter license plate: ");
                    String plate = scanner.nextLine();
                    
                    Vehicle vehicle;
                    try {
                        switch (type) {
                            case "CAR": vehicle = new Car(plate); break;
                            case "BIKE": vehicle = new Bike(plate); break;
                            case "TRUCK": vehicle = new Truck(plate); break;
                            default: throw new Exception("Invalid vehicle type.");
                        }
                        
                        Ticket ticket = parkingLot.parkVehicle(vehicle);
                        System.out.println("\nSlot allocated: " + ticket.getSlot().getSlotNumber());
                        System.out.println("Ticket ID: " + ticket.getTicketID());
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                
                case 2:
                    System.out.print("Enter Ticket ID: ");
                    String ticketID = scanner.nextLine();
                    try {
                        Ticket exitTicket = parkingLot.unparkVehicle(ticketID);
                        System.out.println("\n--- Exit Receipt ---");
                        System.out.println(exitTicket);
                        System.out.println("--------------------");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                
                case 3:
                    parkingLot.viewStatus();
                    break;
                
                case 4:
                    parkingLot.generateRevenueReport();
                    break;

                case 5:
                    System.out.println("1. Standard (Hourly)");
                    System.out.println("2. Night (1.5x Premium)");
                    System.out.print("Select strategy: ");
                    String strategyChoice = scanner.nextLine();
                    if (strategyChoice.equals("1")) {
                        parkingLot.setPricingStrategy(new HourlyPricing());
                        System.out.println("Switched to Standard Pricing.");
                    } else if (strategyChoice.equals("2")) {
                        parkingLot.setPricingStrategy(new NightPricing());
                        System.out.println("Switched to Night Pricing.");
                    } else {
                        System.out.println("Invalid choice.");
                    }
                    break;
                
                case 6:
                    System.out.println("Exiting system. Goodbye!");
                    scanner.close();
                    return;
                
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
