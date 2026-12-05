/**
 * Car - subclass of Vehicle (INHERITANCE).
 * Overrides the abstract methods (METHOD OVERRIDING).
 */
public class Car extends Vehicle {

    private static final double RATE_PER_HOUR = 20.0;

    public Car(String vehicleNumber) {
        super(vehicleNumber);           // call the parent constructor
    }

    @Override
    public String getVehicleType() { return "Car"; }

    @Override
    public double getHourlyRate() { return RATE_PER_HOUR; }

    /** Car fee = billable hours x Rs. 20 */
    @Override
    public double calculateFee(long parkedMinutes) {
        return getBillableHours(parkedMinutes) * RATE_PER_HOUR;
    }
}