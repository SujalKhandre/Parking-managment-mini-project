/**
 * Truck - subclass of Vehicle.
 * Trucks pay a higher hourly rate PLUS a fixed handling charge,
 * which shows that each subclass can use its own fee logic (polymorphism).
 */
public class Truck extends Vehicle {

    private static final double RATE_PER_HOUR = 50.0;
    private static final double HANDLING_CHARGE = 30.0;

    public Truck(String vehicleNumber) {
        super(vehicleNumber);
    }

    @Override
    public String getVehicleType() { return "Truck"; }

    @Override
    public double getHourlyRate() { return RATE_PER_HOUR; }

    /** Truck fee = (billable hours x Rs. 50) + Rs. 30 handling charge */
    @Override
    public double calculateFee(long parkedMinutes) {
        return getBillableHours(parkedMinutes) * RATE_PER_HOUR + HANDLING_CHARGE;
    }

    /** Overrides the optional method from Vehicle. */
    @Override
    public String getFeeNote() {
        return "Hourly rate + Rs. 30 handling charge";
    }
}