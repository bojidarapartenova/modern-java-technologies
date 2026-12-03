package bg.sofia.uni.fmi.mjt.parking.vehicle;

public class Jeep extends AbstractVehicle {
    private final int surcharge = 20;

    public Jeep(LicensePlate licensePlate) {
        super(licensePlate);
    }

    @Override
    public int getSurcharge() {
        return surcharge;
    }
}
