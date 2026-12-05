/**
 * ParkingException - base class for all CUSTOM (user-defined) exceptions.
 * Extending Exception makes these CHECKED exceptions, so Java forces us to handle them.
 *
 * Specific exceptions are nested static classes so everything stays in one file.
 */
public class ParkingException extends Exception {

    public ParkingException(String message) {
        super(message);
    }

    /** Title shown in the error dialog. Subclasses override it. */
    public String getErrorTitle() {
        return "Parking Error";
    }

    /** Thrown when the vehicle number format is wrong or empty. */
    public static class InvalidVehicleNumberException extends ParkingException {
        public InvalidVehicleNumberException(String message) { super(message); }

        @Override
        public String getErrorTitle() { return "Invalid Vehicle Number"; }
    }

    /** Thrown when no parking slot is free. */
    public static class SlotUnavailableException extends ParkingException {
        public SlotUnavailableException(String message) { super(message); }

        @Override
        public String getErrorTitle() { return "Parking Full"; }
    }

    /** Thrown when trying to remove a vehicle that is not parked. */
    public static class VehicleNotFoundException extends ParkingException {
        public VehicleNotFoundException(String vehicleNumber) {
            super("Vehicle " + vehicleNumber + " is not currently parked.");
        }

        @Override
        public String getErrorTitle() { return "Vehicle Not Found"; }
    }

    /** Thrown when the same vehicle tries to enter twice. */
    public static class DuplicateVehicleException extends ParkingException {
        public DuplicateVehicleException(String vehicleNumber) {
            super("Vehicle " + vehicleNumber + " is already parked.");
        }

        @Override
        public String getErrorTitle() { return "Duplicate Entry"; }
    }

    /** Thrown for any other invalid user input (e.g. no vehicle type, bad hours). */
    public static class InvalidInputException extends ParkingException {
        public InvalidInputException(String message) { super(message); }

        @Override
        public String getErrorTitle() { return "Invalid Input"; }
    }
}