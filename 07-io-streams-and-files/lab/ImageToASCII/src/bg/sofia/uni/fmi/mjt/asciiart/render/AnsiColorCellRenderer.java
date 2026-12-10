package bg.sofia.uni.fmi.mjt.asciiart.render;

import java.awt.Color;
import java.util.Locale;

public class AnsiColorCellRenderer implements CellRenderer {

    private static final String ANSI_CELL_FORMAT = "\u001B[38;2;%d;%d;%dm%c";
    private static final String ANSI_RESET = "\u001B[0m";

    @Override
    public void appendCell(StringBuilder output, char symbol, int rgb) {
        validateOutput(output);

        Color color = new Color(rgb);

        String coloredSymbol = String.format(
                Locale.ROOT, ANSI_CELL_FORMAT,
                color.getRed(), color.getGreen(), color.getBlue(), symbol
        );

        output.append(coloredSymbol);
    }

    @Override
    public void endRow(StringBuilder output) {
        validateOutput(output);

        output.append(ANSI_RESET);
    }

    private static void validateOutput(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output must not be null");
        }
    }
}
