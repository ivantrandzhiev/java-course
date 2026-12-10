package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.CellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAsciiArtConverterTest {

    private BrightnessConverter brightnessConverter;
    private CharacterRamp ramp;
    private CellRenderer renderer;
    private AsciiArtConverter converter;

    @BeforeEach
    void setUp() {
        brightnessConverter = new LuminanceBrightness();
        ramp = new DensityRamp();
        renderer = new PlainCellRenderer();

        converter = new DefaultAsciiArtConverter(brightnessConverter, ramp, renderer);
    }

    @Test
    void testConstructorWithNullBrightnessConverter() {
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(null, ramp, renderer),
                "Null brightness converter should be rejected");
    }

    @Test
    void testConstructorWithNullRamp() {
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(brightnessConverter, null, renderer),
                "Null character ramp should be rejected");
    }

    @Test
    void testConstructorWithNullRenderer() {
        assertThrows(IllegalArgumentException.class,
                () -> new DefaultAsciiArtConverter(brightnessConverter, ramp, null),
                "Null cell renderer should be rejected");
    }

    @Test
    void testConvertWithNullImage() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(null, 1),
                "Null image should be rejected");
    }

    @Test
    void testConvertWithNonPositiveOutputWidth() {
        BufferedImage image = createImage(4, 4);

        assertThrows(IllegalArgumentException.class, () -> converter.convert(image, 0),
                "Zero output width should be rejected");

        assertThrows(IllegalArgumentException.class, () -> converter.convert(image, -1),
                "Negative output width should be rejected");
    }

    @Test
    void testConvertWithOutputWidthGreaterThanImageWidth() {
        BufferedImage image = createImage(4, 4);

        assertThrows(IllegalArgumentException.class, () -> converter.convert(image, 5),
                "Output width greater than image width should be rejected");
    }

    @Test
    void testConvertWithNoCompleteRows() {
        BufferedImage image = createImage(4, 1);

        assertEquals("", converter.convert(image, 2),
                "Image without complete cell rows should produce empty ASCII art");
    }

    @Test
    void testConvertWithUniformBrightness() {
        BufferedImage image = createImage(2, 4);

        fillImage(image, new Color(128, 128, 128));

        assertEquals("==\n==", converter.convert(image, 2),
                "Uniform brightness should remain unchanged after contrast correction");
    }

    @Test
    void testConvertWithDifferentBrightnessValues() {
        BufferedImage image = createImage(11, 9);
        Graphics2D graphics = image.createGraphics();

        try {
            graphics.setColor(new Color(125, 125, 125));
            graphics.fillRect(0, 0, 10, 8);

            graphics.setColor(new Color(40, 40, 40));
            graphics.fillRect(0, 0, 2, 4);

            graphics.setColor(new Color(210, 210, 210));
            graphics.fillRect(0, 4, 2, 4);
        } finally {
            graphics.dispose();
        }

        assertEquals("@====\n ====", converter.convert(image, 4),
                "Conversion should stretch contrast and ignore incomplete cells");
    }

    @Test
    void testConvertWithAverageCellColor() {
        BufferedImage image = createImage(1, 2);

        image.setRGB(0, 0, Color.RED.getRGB());
        image.setRGB(0, 1, Color.BLUE.getRGB());

        assertEquals("#", converter.convert(image, 1),
                "Symbol should be determined by the average cell color");
    }

    @Test
    void testConvertWithAnsiColorRenderer() {
        BufferedImage image = createImage(2, 2);

        image.setRGB(0, 0, Color.RED.getRGB());
        image.setRGB(0, 1, Color.BLUE.getRGB());
        image.setRGB(1, 0, Color.WHITE.getRGB());
        image.setRGB(1, 1, Color.WHITE.getRGB());

        AsciiArtConverter colorConverter = new DefaultAsciiArtConverter(
                brightnessConverter, ramp, new AnsiColorCellRenderer());

        String expected = "\u001B[38;2;127;0;127m@" + "\u001B[38;2;255;255;255m " + "\u001B[0m";

        assertEquals(expected, colorConverter.convert(image, 2),
                "Colored ASCII art should preserve the original average RGB colors");
    }

    private static BufferedImage createImage(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    private static void fillImage(BufferedImage image, Color color) {
        Graphics2D graphics = image.createGraphics();

        try {
            graphics.setColor(color);
            graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        } finally {
            graphics.dispose();
        }
    }
}