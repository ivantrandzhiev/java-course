package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;

import java.awt.image.BufferedImage;

public class DefaultAsciiArtConverter implements AsciiArtConverter {

    private final CellSampler cellSampler;
    private final CharacterRamp ramp;
    private final CellRenderer renderer;

    public DefaultAsciiArtConverter(BrightnessConverter brightnessConverter, CharacterRamp ramp,
                                    CellRenderer renderer) {
        if (brightnessConverter == null) {
            throw new IllegalArgumentException("Brightness converter must not be null");
        }

        if (ramp == null) {
            throw new IllegalArgumentException("Character ramp must not be null");
        }

        if (renderer == null) {
            throw new IllegalArgumentException("Cell renderer must not be null");
        }

        this.cellSampler = new CellSampler(brightnessConverter);
        this.ramp = ramp;
        this.renderer = renderer;
    }

    @Override
    public String convert(BufferedImage image, int outputWidth) {
        validateInput(image, outputWidth);

        GridDimensions dimensions = GridDimensions.from(image.getWidth(), image.getHeight(), outputWidth);

        if (dimensions.rows() == 0) {
            return "";
        }

        ImageCell[][] cells = sampleCells(image, dimensions);
        BrightnessRange range = BrightnessRange.from(cells);

        return renderCells(cells, range);
    }

    private ImageCell[][] sampleCells(BufferedImage image, GridDimensions dimensions) {
        ImageCell[][] cells = new ImageCell[dimensions.rows()][dimensions.columns()];

        for (int row = 0; row < dimensions.rows(); row++) {
            for (int column = 0; column < dimensions.columns(); column++) {
                cells[row][column] = cellSampler.sample(image, dimensions, row, column);
            }
        }

        return cells;
    }

    private String renderCells(ImageCell[][] cells, BrightnessRange range) {
        StringBuilder output = new StringBuilder();

        for (int row = 0; row < cells.length; row++) {
            renderRow(output, cells[row], range);

            if (row < cells.length - 1) {
                output.append('\n');
            }
        }

        return output.toString();
    }

    private void renderRow(StringBuilder output, ImageCell[] row, BrightnessRange range) {
        for (ImageCell cell : row) {
            int brightness = range.stretch(cell.brightness());
            char symbol = ramp.charFor(brightness);

            renderer.appendCell(output, symbol, cell.rgb());
        }

        renderer.endRow(output);
    }

    private static void validateInput(BufferedImage image, int outputWidth) {
        if (image == null) {
            throw new IllegalArgumentException("Image must not be null");
        }

        if (outputWidth <= 0) {
            throw new IllegalArgumentException("Output width must be positive");
        }

        if (outputWidth > image.getWidth()) {
            throw new IllegalArgumentException("Output width must not exceed image width");
        }
    }
}
