public class ParkingSlot {
    private int slotNumber;
    private boolean isOccupied;
    private VehicleType supportedType;
    private Vehicle parkedVehicle;

    public ParkingSlot(int slotNumber, VehicleType supportedType) {
        this.slotNumber = slotNumber;
        this.supportedType = supportedType;
        this.isOccupied = false;
        this.parkedVehicle = null;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public VehicleType getSupportedType() {
        return supportedType;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    public void park(Vehicle vehicle) {
        this.parkedVehicle = vehicle;
        this.isOccupied = true;
    }

    public void unpark() {
        this.parkedVehicle = null;
        this.isOccupied = false;
    }

    @Override
    public String toString() {
        return "Slot " + slotNumber + " [" + supportedType + "] - " + (isOccupied ? "Occupied by " + parkedVehicle : "Available");
    }
}
