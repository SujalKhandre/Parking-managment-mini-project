/**
 * ParkingSlot - represents one parking space.
 * ENCAPSULATION: fields are private; the outside world uses methods only.
 */
public class ParkingSlot {

    private final int slotNumber;
    private Vehicle vehicle;            // null means the slot is free

    public ParkingSlot(int slotNumber) {
        this.slotNumber = slotNumber;
        this.vehicle = null;
    }

    public int getSlotNumber() { return slotNumber; }

    public Vehicle getVehicle() { return vehicle; }

    public boolean isOccupied() { return vehicle != null; }

    /** Parks a vehicle here. Throws an exception if the slot is already taken. */
    public void parkVehicle(Vehicle v) throws ParkingException.SlotUnavailableException {
        if (isOccupied()) {
            throw new ParkingException.SlotUnavailableException(
                    "Slot " + slotNumber + " is already occupied.");
        }
        this.vehicle = v;
    }

    /** Empties the slot and returns the vehicle that was parked. */
    public Vehicle removeVehicle() {
        Vehicle removed = this.vehicle;
        this.vehicle = null;
        return removed;
    }
}