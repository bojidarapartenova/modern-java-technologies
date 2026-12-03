package bg.sofia.uni.fmi.mjt.parking.location;

public record Location(double x, double y) {
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
