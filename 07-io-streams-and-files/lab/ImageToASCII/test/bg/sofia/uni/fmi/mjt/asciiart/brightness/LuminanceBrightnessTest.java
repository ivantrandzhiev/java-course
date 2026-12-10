package bg.sofia.uni.fmi.mjt.asciiart.brightness;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LuminanceBrightnessTest {

    private BrightnessConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LuminanceBrightness();
    }

    @Test
    void testBrightnessWithBlackColor() {
        assertEquals(0, converter.brightness(Color.BLACK.getRGB()),
                "Black color should have minimum brightness");
    }

    @Test
    void testBrightnessWithWhiteColor() {
        assertEquals(255, converter.brightness(Color.WHITE.getRGB()),
                "White color should have maximum brightness");
    }

    @Test
    void testBrightnessWithPrimaryColors() {
        assertEquals(76, converter.brightness(Color.RED.getRGB()),
                "Red color brightness should be 76");

        assertEquals(150, converter.brightness(Color.GREEN.getRGB()),
                "Green color brightness should be 150");

        assertEquals(29, converter.brightness(Color.BLUE.getRGB()),
                "Blue color brightness should be 29");
    }

    @Test
    void testBrightnessWithMixedColor() {
        Color color = new Color(100, 150, 200);

        assertEquals(141, converter.brightness(color.getRGB()),
                "Mixed color brightness should be rounded correctly");
    }

    @Test
    void testBrightnessIgnoresAlphaComponent() {
        Color opaque = new Color(100, 150, 200, 255);
        Color transparent = new Color(100, 150, 200, 0);

        assertEquals(converter.brightness(opaque.getRGB()),
                converter.brightness(transparent.getRGB()),
                "Alpha component should not affect brightness");
    }
}