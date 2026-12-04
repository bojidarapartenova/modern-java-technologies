package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;

import java.awt.image.BufferedImage;

public class DefaultAsciiArtConverter implements AsciiArtConverter {
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int BLUE_SHIFT = 0;
    private static final int COLOR_MASK = 0xFF;

    private static final int TOP_LIMIT = 255;

    private BrightnessConverter brightnessConverter;
    private CharacterRamp ramp;
    private CellRenderer renderer;

    /**
     * @throws IllegalArgumentException if brightnessConverter, ramp, or renderer is null
     */
    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter,
                                    CharacterRamp ramp,
                                    CellRenderer renderer) {
        if (brightnessConverter == null || ramp == null || renderer == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        this.brightnessConverter = brightnessConverter;
        this.ramp = ramp;
        this.renderer = renderer;
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        if (image == null) {
            throw new IllegalArgumentException("Image cannot be null");
        }

        if (outputWidth <= 0) {
            throw new IllegalArgumentException("Output width must be positive");
        }

        if (outputWidth > image.getWidth()) {
            throw new IllegalArgumentException("Output width cannot be greater than image width");
        }

        int cellWidth = image.getWidth() / outputWidth;
        int cellHeight = cellWidth * 2;

        int cols = image.getWidth() / cellWidth;
        int rows = image.getHeight() / cellHeight;

        int[][] averageColors = new int[rows][cols];
        int[][] brightnessValues = new int[rows][cols];

        calculateCellValues(image, rows, cols, cellWidth, cellHeight, averageColors, brightnessValues);

        int minBrightness = findMinBrightness(brightnessValues);
        int maxBrightness = findMaxBrightness(brightnessValues);

        return render(averageColors, brightnessValues, minBrightness, maxBrightness);
    }

    private String render(int[][] averageColors, int[][] brightnessValues,
                          int minBrightness, int maxBrightness) {
        StringBuilder output = new StringBuilder();

        for (int row = 0; row < brightnessValues.length; row++) {
            for (int col = 0; col < brightnessValues[row].length; col++) {
                int brightness = brightnessValues[row][col];

                if (minBrightness != maxBrightness) {
                    brightness = stretch(minBrightness, maxBrightness, brightness);
                }

                char symbol = ramp.charFor(brightness);

                renderer.appendCell(output, symbol, averageColors[row][col]);
            }
            renderer.endRow(output);

            if (row < brightnessValues.length - 1) {
                output.append('\n');
            }
        }
        return output.toString();
    }

    private int stretch(int minBrightness, int maxBrightness, int brightness) {
        return (brightness - minBrightness) * TOP_LIMIT / (maxBrightness - minBrightness);
    }

    private void calculateCellValues(BufferedImage image, int rows, int cols, int cellWidth, int cellHeight,
                                     int[][] averageColors, int[][] brightnessValues) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int averageColor = calculateAverageColor(image, row, col, cellWidth, cellHeight);
                averageColors[row][col] = averageColor;

                int brightness = brightnessConverter.brightness(averageColor);
                brightnessValues[row][col] = brightness;
            }
        }
    }

    private int findMinBrightness(int[][] brightnessValues) {
        int min = TOP_LIMIT;

        for (int[] row : brightnessValues) {
            for (int value : row) {
                min = Math.min(min, value);
            }
        }
        return min;
    }

    private int findMaxBrightness(int[][] brightnessValues) {
        int max = 0;

        for (int[] row : brightnessValues) {
            for (int value : row) {
                max = Math.max(max, value);
            }
        }
        return max;
    }

    private int calculateAverageColor(BufferedImage image, int row, int col, int cellWidth, int cellHeight) {
        int redSum = 0;
        int greenSum = 0;
        int blueSum = 0;

        int pixelCount = 0;

        for (int y = row * cellHeight; y < (row + 1) * cellHeight; y++) {
            for (int x = col * cellWidth; x < (col + 1) * cellWidth; x++) {
                int rgb = image.getRGB(x, y);

                redSum += (rgb >> RED_SHIFT) & COLOR_MASK;
                greenSum += (rgb >> GREEN_SHIFT) & COLOR_MASK;
                blueSum += (rgb >> BLUE_SHIFT) & COLOR_MASK;

                pixelCount++;
            }
        }

        int redAverage = redSum / pixelCount;
        int greenAverage = greenSum / pixelCount;
        int blueAverage = blueSum / pixelCount;

        return (redAverage << RED_SHIFT)
            | (greenAverage << GREEN_SHIFT)
            | (blueAverage << BLUE_SHIFT);
    }
}