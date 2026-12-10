package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import java.awt.Color;

public class LuminanceBrightness implements BrightnessConverter {

    private static final double RED_WEIGHT = 0.299;
    private static final double GREEN_WEIGHT = 0.587;
    private static final double BLUE_WEIGHT = 0.114;

    private static final int MIN_BRIGHTNESS = 0;
    private static final int MAX_BRIGHTNESS = 255;

    @Override
    public int brightness(int rgb) {
        Color color = new Color(rgb);

        double luminance = RED_WEIGHT * color.getRed()
                + GREEN_WEIGHT * color.getGreen()
                + BLUE_WEIGHT * color.getBlue();

        return Math.clamp(Math.round(luminance), MIN_BRIGHTNESS, MAX_BRIGHTNESS);
    }
}
