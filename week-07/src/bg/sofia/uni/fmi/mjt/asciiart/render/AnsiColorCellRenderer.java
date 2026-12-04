package bg.sofia.uni.fmi.mjt.asciiart.render;

public class AnsiColorCellRenderer implements CellRenderer {
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;
    private static final int BLUE_SHIFT = 0;
    private static final int COLOR_MASK = 0xFF;

    public AnsiColorCellRenderer() {

    }

    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        int red = (rgb >> RED_SHIFT) & COLOR_MASK;
        int green = (rgb >> GREEN_SHIFT) & COLOR_MASK;
        int blue = (rgb >> BLUE_SHIFT) & COLOR_MASK;

        output.append("\u001B[38;2;")
            .append(red)
            .append(";")
            .append(green)
            .append(";")
            .append(blue)
            .append("m")
            .append(symbol);
    }

    @Override
    public void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        output.append("\u001B[0m");
    }
}
