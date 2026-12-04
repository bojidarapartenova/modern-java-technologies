package bg.sofia.uni.fmi.mjt.asciiart.ramp;

public class DensityRamp implements CharacterRamp {
    private static final String DEFAULT_RAMP = " .:-=+*#%@";
    private static final String INVERTED_RAMP = "@%#*+=-:. ";

    private static final int BOTTOM_LIMIT = 0;
    private static final int TOP_LIMIT = 255;

    private final String ramp;

    /**
     * Creates a ramp with the default mapping: a bright pixel maps to a light
     * character (a space), a dark pixel maps to a dense character ('@').
     */
    public DensityRamp() {
        ramp = DEFAULT_RAMP;
    }

    /**
     * Creates a ramp whose mapping may be inverted.
     *
     * @param inverted if true, the mapping is flipped: a bright pixel maps to a
     *                 dense character and a dark pixel maps to a light one.
     */
    public DensityRamp(boolean inverted) {
        ramp = inverted ? INVERTED_RAMP : DEFAULT_RAMP;
    }

    @Override
    public char charFor(int brightness) {
        if (brightness < BOTTOM_LIMIT || brightness > TOP_LIMIT) {
            throw new IllegalArgumentException("Brightness must be in [0, 255]");
        }

        int index = (int) ((double) (TOP_LIMIT - brightness) / TOP_LIMIT * (ramp.length() - 1));

        return ramp.charAt(index);
    }
}