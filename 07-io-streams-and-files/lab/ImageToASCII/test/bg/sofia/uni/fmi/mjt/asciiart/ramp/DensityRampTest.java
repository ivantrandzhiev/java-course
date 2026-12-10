package bg.sofia.uni.fmi.mjt.asciiart.ramp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DensityRampTest {

    private CharacterRamp ramp;
    private CharacterRamp invertedRamp;

    @BeforeEach
    void setUp() {
        ramp = new DensityRamp();
        invertedRamp = new DensityRamp(true);
    }

    @Test
    void testCharForWithBoundaryBrightness() {
        assertEquals('@', ramp.charFor(0),
                "Minimum brightness should map to the darkest symbol");

        assertEquals(' ', ramp.charFor(255),
                "Maximum brightness should map to the lightest symbol");
    }

    @Test
    void testCharForWithIntermediateBrightness() {
        assertEquals('*', ramp.charFor(64),
                "Brightness of 64 should map to '*'");

        assertEquals('=', ramp.charFor(128),
                "Brightness of 128 should map to '='");

        assertEquals(':', ramp.charFor(192),
                "Brightness of 192 should map to ':'");
    }

    @Test
    void testCharForWithInvertedBoundaryBrightness() {
        assertEquals(' ', invertedRamp.charFor(0),
                "Minimum inverted brightness should map to a space");

        assertEquals('@', invertedRamp.charFor(255),
                "Maximum inverted brightness should map to '@'");
    }

    @Test
    void testCharForWithInvertedIntermediateBrightness() {
        assertEquals(':', invertedRamp.charFor(64),
                "Inverted brightness of 64 should map to ':'");

        assertEquals('*', invertedRamp.charFor(192),
                "Inverted brightness of 192 should map to '*'");
    }

    @Test
    void testCharForWithNegativeBrightness() {
        assertThrows(IllegalArgumentException.class, () -> ramp.charFor(-1),
                "Negative brightness should be rejected");
    }

    @Test
    void testCharForWithBrightnessAboveMaximum() {
        assertThrows(IllegalArgumentException.class, () -> ramp.charFor(256),
                "Brightness above 255 should be rejected");
    }
}