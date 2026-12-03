package bg.sofia.uni.fmi.mjt.parking.vehicle;

public class Car extends AbstractVehicle {
    private final int surcharge = 15;

    public Car(LicensePlate licensePlate) {
        super(licensePlate);
    }

    @Override
    public int getSurcharge() {
        return surcharge;
    }
}
