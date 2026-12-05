/**
 * Bike - subclass of Vehicle.
 * Bikes are cheaper than cars.
 */
public class Bike extends Vehicle {

    private static final double RATE_PER_HOUR = 10.0;

    public Bike(String vehicleNumber) {
        super(vehicleNumber);
    }

    @Override
    public String getVehicleType() { return "Bike"; }

    @Override
    public double getHourlyRate() { return RATE_PER_HOUR; }

    /** Bike fee = billable hours x Rs. 10 */
    @Override
    public double calculateFee(long parkedMinutes) {
        return getBillableHours(parkedMinutes) * RATE_PER_HOUR;
    }
}