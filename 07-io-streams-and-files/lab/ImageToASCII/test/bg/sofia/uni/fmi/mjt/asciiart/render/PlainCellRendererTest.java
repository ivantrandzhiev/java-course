package bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlainCellRendererTest {

    private CellRenderer renderer;
    private StringBuilder output;

    @BeforeEach
    void setUp() {
        renderer = new PlainCellRenderer();
        output = new StringBuilder();
    }

    @Test
    void testAppendCellWithDifferentColors() {
        renderer.appendCell(output, '@', Color.BLACK.getRGB());
        renderer.appendCell(output, '#', Color.RED.getRGB());
        renderer.appendCell(output, ' ', Color.WHITE.getRGB());

        assertEquals("@# ", output.toString(),
                "Plain renderer should append symbols without color formatting");
    }

    @Test
    void testAppendCellWithNullOutput() {
        assertThrows(IllegalArgumentException.class,
                () -> renderer.appendCell(null, '@', Color.BLACK.getRGB()),
                "Null output should be rejected");
    }

    @Test
    void testEndRowDoesNotModifyOutput() {
        output.append("@#.");

        renderer.endRow(output);

        assertEquals("@#.", output.toString(),
                "Plain renderer should not modify output at the end of a row");
    }

    @Test
    void testEndRowWithNullOutput() {
        assertThrows(IllegalArgumentException.class, () -> renderer.endRow(null),
                "Null output should be rejected when ending a row");
    }
}