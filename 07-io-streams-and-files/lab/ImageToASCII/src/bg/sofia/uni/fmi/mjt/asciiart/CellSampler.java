package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;

import java.awt.Color;
import java.awt.image.BufferedImage;

final class CellSampler {

    private static final int RGB_MASK = 0x00FFFFFF;

    private final BrightnessConverter brightnessConverter;

    CellSampler(BrightnessConverter brightnessConverter) {
        this.brightnessConverter = brightnessConverter;
    }

    ImageCell sample(BufferedImage image, GridDimensions dimensions, int row, int column) {
        int rgb = calculateAverageColor(image, dimensions, row, column);
        int brightness = brightnessConverter.brightness(rgb);

        return new ImageCell(rgb, brightness);
    }

    private static int calculateAverageColor(BufferedImage image, GridDimensions dimensions,
                                             int row, int column) {
        int startX = column * dimensions.cellWidth();
        int startY = row * dimensions.cellHeight();
        int endX = startX + dimensions.cellWidth();
        int endY = startY + dimensions.cellHeight();

        long redSum = 0;
        long greenSum = 0;
        long blueSum = 0;

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                Color color = new Color(image.getRGB(x, y));

                redSum += color.getRed();
                greenSum += color.getGreen();
                blueSum += color.getBlue();
            }
        }

        long pixelCount = (long) dimensions.cellWidth() * dimensions.cellHeight();

        int averageRed = (int) (redSum / pixelCount);
        int averageGreen = (int) (greenSum / pixelCount);
        int averageBlue = (int) (blueSum / pixelCount);

        return new Color(averageRed, averageGreen, averageBlue).getRGB() & RGB_MASK;
    }
}
