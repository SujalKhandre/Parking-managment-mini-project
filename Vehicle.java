import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Vehicle - ABSTRACT BASE CLASS.
 *
 * OOP concepts shown here:
 *  - Abstraction   : the class is abstract, so "new Vehicle()" is not allowed.
 *                    It only defines what every vehicle must provide.
 *  - Encapsulation : fields are private and accessed only through getters.
 *  - Polymorphism  : subclasses override calculateFee() and the other abstract methods.
 */
public abstract class Vehicle {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String vehicleNumber;      // encapsulated (private) data
    private final LocalDateTime entryTime;   // set automatically when the vehicle enters

    /** Constructor: stores the vehicle number and records the current time as entry time. */
    public Vehicle(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
        this.entryTime = LocalDateTime.now();
    }

    // ---------- Getters (encapsulation) ----------
    public String getVehicleNumber() { return vehicleNumber; }

    public LocalDateTime getEntryTime() { return entryTime; }

    public String getFormattedEntryTime() { return format(entryTime); }

    /** Helper used by the receipt to print date-time values. */
    public static String format(LocalDateTime time) { return time.format(FORMAT); }

    /** Minutes the vehicle has actually been parked until now. */
    public long getParkedMinutes() {
        return Duration.between(entryTime, LocalDateTime.now()).toMinutes();
    }

    /** Parking is billed per hour; any started hour counts, minimum 1 hour. */
    public long getBillableHours(long minutes) {
        long hours = (minutes + 59) / 60;   // rounds up
        return Math.max(1, hours);
    }

    // ---------- Abstract methods: every subclass MUST implement these ----------
    public abstract String getVehicleType();

    public abstract double getHourlyRate();

    /** Each vehicle type calculates its fee differently (runtime polymorphism). */
    public abstract double calculateFee(long parkedMinutes);

    /** Normal method that subclasses MAY override. */
    public String getFeeNote() {
        return "Standard hourly charge";
    }
}