import java.util.*;
import java.time.Duration;

public class ParkingLot {
    private final List<ParkingSlot> slots;
    private final Map<String, Ticket> activeTickets;
    private PricingStrategy pricingStrategy;
    private static int ticketCounter = 1000;

    public ParkingLot(int carSlots, int bikeSlots, int truckSlots) {
        slots = new ArrayList<>();
        activeTickets = new HashMap<>();
        pricingStrategy = new HourlyPricing();

        int id = 1;
        for (int i = 0; i < carSlots; i++) slots.add(new ParkingSlot(id++, VehicleType.CAR));
        for (int i = 0; i < bikeSlots; i++) slots.add(new ParkingSlot(id++, VehicleType.BIKE));
        for (int i = 0; i < truckSlots; i++) slots.add(new ParkingSlot(id++, VehicleType.TRUCK));
    }

    public synchronized Ticket parkVehicle(Vehicle vehicle) throws Exception {
        for (Ticket t : activeTickets.values()) {
            if (t.getVehicle().getLicensePlate().equalsIgnoreCase(vehicle.getLicensePlate())) {
                throw new Exception("Vehicle already parked.");
            }
        }

        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied() && slot.getSupportedType() == vehicle.getType()) {
                slot.park(vehicle);
                String ticketID = "T" + (++ticketCounter);
                Ticket ticket = new Ticket(ticketID, vehicle, slot);
                activeTickets.put(ticketID, ticket);
                return ticket;
            }
        }
        throw new Exception("No available slots.");
    }

    // Method Overloading: Park by license plate and type
    public synchronized Ticket parkVehicle(String plate, VehicleType type) throws Exception {
        Vehicle vehicle;
        switch (type) {
            case CAR: vehicle = new Car(plate); break;
            case BIKE: vehicle = new Bike(plate); break;
            case TRUCK: vehicle = new Truck(plate); break;
            default: throw new Exception("Unsupported vehicle type.");
        }
        return parkVehicle(vehicle);
    }

    public synchronized Ticket unparkVehicle(String ticketID) throws Exception {
        if (!activeTickets.containsKey(ticketID)) {
            throw new Exception("Invalid Ticket ID.");
        }

        Ticket ticket = activeTickets.get(ticketID);
        long durationMillis = Duration.between(ticket.getEntryTime(), java.time.LocalDateTime.now()).toMillis();
        double fee = pricingStrategy.calculateFee(durationMillis, ticket.getVehicle().getType());
        ticket.markExit(fee);
        ticket.getSlot().unpark();
        activeTickets.remove(ticketID);
        
        FileManager.logTicketAsync(ticket);
        return ticket;
    }

    // Method Overloading: Unpark by slot number
    public synchronized Ticket unparkVehicle(int slotID) throws Exception {
        return unparkBySlot(slotID);
    }

    // NEW: Unpark by Slot ID for simplified Web Interface
    public synchronized Ticket unparkBySlot(int slotID) throws Exception {
        String foundTicketID = null;
        for (Ticket t : activeTickets.values()) {
            if (t.getSlot().getSlotNumber() == slotID) {
                foundTicketID = t.getTicketID();
                break;
            }
        }
        
        if (foundTicketID == null) {
            throw new Exception("No active vehicle found in Slot " + slotID);
        }
        
        return unparkVehicle(foundTicketID);
    }

    public synchronized String toJson() {
        StringBuilder json = new StringBuilder();
        json.append("{ \"revenue\": ").append(FileManager.getTotalRevenue()).append(", \"slots\": [");
        for (int i = 0; i < slots.size(); i++) {
            ParkingSlot s = slots.get(i);
            json.append("{")
                .append("\"id\": ").append(s.getSlotNumber()).append(",")
                .append("\"type\": \"").append(s.getSupportedType()).append("\",")
                .append("\"occupied\": ").append(s.isOccupied()).append(",")
                .append("\"plate\": \"").append(s.isOccupied() ? s.getParkedVehicle().getLicensePlate() : "").append("\"")
                .append("}");
            if (i < slots.size() - 1) json.append(",");
        }
        json.append("]}");
        return json.toString();
    }

    public synchronized void setPricingStrategy(PricingStrategy strategy) { this.pricingStrategy = strategy; }
    public synchronized List<ParkingSlot> getSlots() { return new ArrayList<>(slots); }
    public synchronized void viewStatus() {
        System.out.println("\n--- Status ---");
        for (ParkingSlot s : slots) System.out.println(s);
    }
    public synchronized void generateRevenueReport() {
        System.out.println("\nTotal Revenue: \u20B9" + FileManager.getTotalRevenue());
    }
}
