package bg.sofia.uni.fmi.mjt.asciiart.ramp;

public class DensityRamp implements CharacterRamp {

    private static final String RAMP = " .:-=+*#%@";

    private static final int MIN_BRIGHTNESS = 0;
    private static final int MAX_BRIGHTNESS = 255;

    private final boolean inverted;

    public DensityRamp() {
        this(false);
    }

    public DensityRamp(boolean inverted) {
        this.inverted = inverted;
    }

    @Override
    public char charFor(int brightness) {
        validateBrightness(brightness);

        int adjustedBrightness = inverted ? brightness : MAX_BRIGHTNESS - brightness;

        int index = adjustedBrightness * (RAMP.length() - 1) / MAX_BRIGHTNESS;

        return RAMP.charAt(index);
    }

    private static void validateBrightness(int brightness) {
        if (brightness < MIN_BRIGHTNESS || brightness > MAX_BRIGHTNESS) {
            throw new IllegalArgumentException("Brightness must be between 0 and 255");
        }
    }
}