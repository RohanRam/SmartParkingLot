import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {
    private String ticketID;
    private Vehicle vehicle;
    private ParkingSlot slot;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;

    public Ticket(String ticketID, Vehicle vehicle, ParkingSlot slot) {
        this(ticketID, vehicle, slot, LocalDateTime.now());
    }

    // Method Overloading: Constructor with custom entry time
    public Ticket(String ticketID, Vehicle vehicle, ParkingSlot slot, LocalDateTime entryTime) {
        this.ticketID = ticketID;
        this.vehicle = vehicle;
        this.slot = slot;
        this.entryTime = entryTime;
    }

    public String getTicketID() {
        return ticketID;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSlot getSlot() {
        return slot;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getFee() {
        return fee;
    }

    public void markExit(double fee) {
        this.exitTime = LocalDateTime.now();
        this.fee = fee;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Ticket ID: " + ticketID + "\n" +
               "Vehicle: " + vehicle + "\n" +
               "Slot: " + slot.getSlotNumber() + "\n" +
               "Entry: " + entryTime.format(formatter) + "\n" +
               (exitTime != null ? "Exit: " + exitTime.format(formatter) + "\nFee: \u20B9" + fee : "Status: Active");
    }
}
