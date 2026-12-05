import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ParkingManager - the "brain" of the application (business logic).
 * It uses Java COLLECTIONS:
 *   - ArrayList : stores all parking slots in order
 *   - HashMap   : finds a parked vehicle quickly by its number
 */
public class ParkingManager {

    private final List<ParkingSlot> slots = new ArrayList<>();
    private final Map<String, ParkingSlot> parkedVehicles = new HashMap<>();

    /** Creates the given number of empty slots. */
    public ParkingManager(int totalSlots) {
        if (totalSlots <= 0) {
            throw new IllegalArgumentException("Total slots must be positive.");
        }
        for (int i = 1; i <= totalSlots; i++) {
            slots.add(new ParkingSlot(i));
        }
    }

    // ------------------------------------------------------------
    // Validation
    // ------------------------------------------------------------

    /**
     * Cleans and validates a vehicle number.
     * Valid format example: MH12AB1234 (spaces and hyphens are ignored).
     * Pattern = 2 letters + 1-2 digits + 1-3 letters + 4 digits.
     */
    public static String validateVehicleNumber(String raw)
            throws ParkingException.InvalidVehicleNumberException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ParkingException.InvalidVehicleNumberException(
                    "Vehicle number cannot be empty.");
        }
        String number = raw.trim().toUpperCase().replaceAll("[\\s-]", "");
        if (!number.matches("^[A-Z]{2}[0-9]{1,2}[A-Z]{1,3}[0-9]{4}$")) {
            throw new ParkingException.InvalidVehicleNumberException(
                    "Invalid vehicle number: \"" + raw.trim() + "\"\n"
                  + "Use a format like MH12AB1234.");
        }
        return number;
    }

    // ------------------------------------------------------------
    // Vehicle Entry
    // ------------------------------------------------------------

    /**
     * Parks a vehicle in the first free slot and returns that slot.
     * Throws a custom exception if the number is invalid, the vehicle is already
     * parked, or the parking area is full.
     */
    public ParkingSlot parkVehicle(String rawNumber, String type) throws ParkingException {
        String number = validateVehicleNumber(rawNumber);

        if (parkedVehicles.containsKey(number)) {
            throw new ParkingException.DuplicateVehicleException(number);
        }

        ParkingSlot freeSlot = findFreeSlot();
        if (freeSlot == null) {
            throw new ParkingException.SlotUnavailableException(
                    "Sorry, all parking slots are occupied.");
        }

        Vehicle vehicle = createVehicle(type, number);   // polymorphism: Vehicle reference
        freeSlot.parkVehicle(vehicle);
        parkedVehicles.put(number, freeSlot);
        return freeSlot;
    }

    /** Factory method: creates the correct subclass but returns it as a Vehicle. */
    private Vehicle createVehicle(String type, String number)
            throws ParkingException.InvalidInputException {
        if (type == null) {
            throw new ParkingException.InvalidInputException("Please select a vehicle type.");
        }
        switch (type) {
            case "Car":   return new Car(number);
            case "Bike":  return new Bike(number);
            case "Truck": return new Truck(number);
            default:
                throw new ParkingException.InvalidInputException(
                        "Unknown vehicle type: " + type);
        }
    }

    /** Looks through the list for the first slot that is not occupied. */
    private ParkingSlot findFreeSlot() {
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied()) {
                return slot;
            }
        }
        return null;
    }

    // ------------------------------------------------------------
    // Vehicle Exit and Fee Calculation
    // ------------------------------------------------------------

    /**
     * Removes a vehicle and returns the receipt.
     * extraHours is a DEMO option: it adds hours to the parked time so you can
     * show fee calculation without waiting for real hours to pass.
     */
    public Receipt exitVehicle(String rawNumber, int extraHours) throws ParkingException {
        Receipt receipt = buildReceipt(rawNumber, extraHours);
        ParkingSlot slot = parkedVehicles.remove(receipt.getVehicle().getVehicleNumber());
        slot.removeVehicle();
        return receipt;
    }

    /** Calculates the current fee WITHOUT removing the vehicle (fee preview). */
    public Receipt calculateCurrentFee(String rawNumber, int extraHours) throws ParkingException {
        return buildReceipt(rawNumber, extraHours);
    }

    /** Shared logic: finds the vehicle, calculates the fee and builds a receipt object. */
    private Receipt buildReceipt(String rawNumber, int extraHours) throws ParkingException {
        if (extraHours < 0) {
            throw new ParkingException.InvalidInputException("Extra hours cannot be negative.");
        }
        String number = validateVehicleNumber(rawNumber);
        ParkingSlot slot = parkedVehicles.get(number);
        if (slot == null) {
            throw new ParkingException.VehicleNotFoundException(number);
        }

        Vehicle vehicle = slot.getVehicle();
        long minutes = vehicle.getParkedMinutes() + extraHours * 60L;

        // RUNTIME POLYMORPHISM: the correct calculateFee() (Car/Bike/Truck)
        // is chosen automatically depending on the real object type.
        double fee = vehicle.calculateFee(minutes);

        LocalDateTime exitTime = vehicle.getEntryTime().plusMinutes(minutes);
        return new Receipt(vehicle, slot.getSlotNumber(), exitTime, minutes, fee);
    }

    // ------------------------------------------------------------
    // Information methods used by the GUI
    // ------------------------------------------------------------

    public int getTotalSlots() { return slots.size(); }

    public int getOccupiedCount() { return parkedVehicles.size(); }

    public int getAvailableCount() { return slots.size() - parkedVehicles.size(); }

    /** All slots (used to draw the slot map). */
    public List<ParkingSlot> getSlots() { return slots; }

    /** Only the occupied slots (used to fill the table). */
    public List<ParkingSlot> getParkedSlots() {
        List<ParkingSlot> occupied = new ArrayList<>();
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied()) {
                occupied.add(slot);
            }
        }
        return occupied;
    }

    // ------------------------------------------------------------
    // Receipt (nested class)
    // ------------------------------------------------------------

    /** Holds all details of a finished (or previewed) parking session. */
    public static class Receipt {
        private final Vehicle vehicle;
        private final int slotNumber;
        private final LocalDateTime exitTime;
        private final long minutes;
        private final double fee;

        public Receipt(Vehicle vehicle, int slotNumber, LocalDateTime exitTime,
                       long minutes, double fee) {
            this.vehicle = vehicle;
            this.slotNumber = slotNumber;
            this.exitTime = exitTime;
            this.minutes = minutes;
            this.fee = fee;
        }

        public Vehicle getVehicle() { return vehicle; }

        public double getFee() { return fee; }

        /** Builds the printable receipt text. */
        public String toText(String heading) {
            StringBuilder sb = new StringBuilder();
            sb.append("==========================================\n");
            sb.append(String.format("   %s%n", heading));
            sb.append("==========================================\n");
            sb.append(String.format("Vehicle Number : %s%n", vehicle.getVehicleNumber()));
            sb.append(String.format("Vehicle Type   : %s%n", vehicle.getVehicleType()));
            sb.append(String.format("Slot Number    : %d%n", slotNumber));
            sb.append(String.format("Entry Time     : %s%n", vehicle.getFormattedEntryTime()));
            sb.append(String.format("Exit Time      : %s%n", Vehicle.format(exitTime)));
            sb.append(String.format("Duration       : %d hr %d min%n", minutes / 60, minutes % 60));
            sb.append(String.format("Billed Hours   : %d%n", vehicle.getBillableHours(minutes)));
            sb.append(String.format("Rate per Hour  : Rs. %.2f%n", vehicle.getHourlyRate()));
            sb.append(String.format("Charge Type    : %s%n", vehicle.getFeeNote()));
            sb.append("------------------------------------------\n");
            sb.append(String.format("TOTAL FEE      : Rs. %.2f%n", fee));
            sb.append("==========================================\n");
            return sb.toString();
        }
    }
}