package bg.sofia.uni.fmi.mjt.asciiart.brightness;

public class LuminanceBrightness implements BrightnessConverter {
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int BLUE_SHIFT = 0;
    private static final int COLOR_MASK = 0xFF;

    private static final double RED_WEIGHT = 0.299;
    private static final double GREEN_WEIGHT = 0.587;
    private static final double BLUE_WEIGHT = 0.114;

    private static final int BOTTOM_LIMIT = 0;
    private static final int TOP_LIMIT = 255;

    public LuminanceBrightness() {

    }

    @Override
    public int brightness(int rgb) {
        int red = (rgb >> RED_SHIFT) & COLOR_MASK;
        int green = (rgb >> GREEN_SHIFT) & COLOR_MASK;
        int blue = (rgb >> BLUE_SHIFT) & COLOR_MASK;

        double brightness = RED_WEIGHT * red + GREEN_WEIGHT * green + BLUE_WEIGHT * blue;

        return (int)Math.clamp(Math.round(brightness), BOTTOM_LIMIT, TOP_LIMIT);
    }
}
