package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalFileSystemImageManagerTest {

    @TempDir
    private Path tempDirectory;

    private FileSystemImageManager manager;

    @BeforeEach
    void setUp() {
        manager = new LocalFileSystemImageManager();
    }

    @Test
    void testLoadImageWithValidPngFile() throws IOException {
        Path imagePath = createImage("image.png", "png");

        BufferedImage image = manager.loadImage(imagePath.toFile());

        assertEquals(4, image.getWidth(),
                "Loaded image should preserve its width");

        assertEquals(4, image.getHeight(),
                "Loaded image should preserve its height");

        assertEquals(Color.RED.getRGB(), image.getRGB(0, 0),
                "Loaded image should preserve its pixel colors");
    }

    @Test
    void testLoadImageWithNullFile() {
        assertThrows(IllegalArgumentException.class, () -> manager.loadImage(null),
                "Null image file should be rejected");
    }

    @Test
    void testLoadImageWithNonExistingFile() {
        Path imagePath = tempDirectory.resolve("missing.png");

        assertThrows(IOException.class, () -> manager.loadImage(imagePath.toFile()),
                "Non-existing image file should be rejected");
    }

    @Test
    void testLoadImageWithDirectory() {
        assertThrows(IOException.class, () -> manager.loadImage(tempDirectory.toFile()),
                "Directory should not be accepted as an image file");
    }

    @Test
    void testLoadImageWithUnrecognizedFormat() throws IOException {
        Path file = tempDirectory.resolve("invalid.png");

        Files.writeString(file, "Not an image");

        assertThrows(IOException.class, () -> manager.loadImage(file.toFile()),
                "File with unrecognized image format should be rejected");
    }

    @Test
    void testLoadImageWithUnsupportedFormat() throws IOException {
        Path imagePath = createImage("image.gif", "gif");

        assertThrows(IOException.class, () -> manager.loadImage(imagePath.toFile()),
                "GIF format should not be supported");
    }

    @Test
    void testLoadImagesFromDirectoryWithSupportedFormats() throws IOException {
        createImage("image.png", "png");
        createImage("image.jpg", "jpeg");
        createImage("image.bmp", "bmp");

        Files.createDirectory(tempDirectory.resolve("nested"));

        List<BufferedImage> images = manager.loadImagesFromDirectory(tempDirectory.toFile());

        assertEquals(3, images.size(),
                "All supported images should be loaded and subdirectories ignored");
    }

    @Test
    void testLoadImagesFromEmptyDirectory() throws IOException {
        List<BufferedImage> images = manager.loadImagesFromDirectory(tempDirectory.toFile());

        assertTrue(images.isEmpty(),
                "Empty directory should produce an empty list");
    }

    @Test
    void testLoadImagesFromDirectoryWithUnsupportedFile() throws IOException {
        createImage("image.png", "png");

        Files.writeString(tempDirectory.resolve("invalid.txt"), "Invalid image");

        assertThrows(IOException.class, () -> manager.loadImagesFromDirectory(tempDirectory.toFile()),
                "Directory containing unsupported files should be rejected");
    }

    @Test
    void testLoadImagesFromDirectoryWithNullDirectory() {
        assertThrows(IllegalArgumentException.class, () -> manager.loadImagesFromDirectory(null),
                "Null directory should be rejected");
    }

    @Test
    void testLoadImagesFromNonExistingDirectory() {
        Path directory = tempDirectory.resolve("missing");

        assertThrows(IOException.class,
                () -> manager.loadImagesFromDirectory(directory.toFile()),
                "Non-existing directory should be rejected");
    }

    @Test
    void testLoadImagesFromDirectoryWithRegularFile() throws IOException {
        Path imagePath = createImage("image.png", "png");

        assertThrows(IOException.class, () -> manager.loadImagesFromDirectory(imagePath.toFile()),
                "Regular file should not be accepted as a directory");
    }

    @Test
    void testSaveAsciiArtWithValidArguments() throws IOException {
        Path textFile = tempDirectory.resolve("output.txt");
        String asciiArt = "@#.\n\u001B[38;2;255;0;0m@\u001B[0m";

        manager.saveAsciiArt(asciiArt, textFile.toFile());

        assertEquals(asciiArt, Files.readString(textFile),
                "Saved file should contain the original ASCII art");
    }

    @Test
    void testSaveAsciiArtWithEmptyString() throws IOException {
        Path textFile = tempDirectory.resolve("empty.txt");

        manager.saveAsciiArt("", textFile.toFile());

        assertEquals("", Files.readString(textFile),
                "Empty ASCII art should produce an empty file");
    }

    @Test
    void testSaveAsciiArtWithNullAsciiArt() {
        Path textFile = tempDirectory.resolve("output.txt");

        assertThrows(IllegalArgumentException.class, () -> manager.saveAsciiArt(null, textFile.toFile()),
                "Null ASCII art should be rejected");
    }

    @Test
    void testSaveAsciiArtWithNullFile() {
        assertThrows(IllegalArgumentException.class, () -> manager.saveAsciiArt("@#.", null),
                "Null text file should be rejected");
    }

    @Test
    void testSaveAsciiArtWithExistingFile() throws IOException {
        Path textFile = tempDirectory.resolve("existing.txt");

        Files.writeString(textFile, "Original content");

        assertThrows(IOException.class, () -> manager.saveAsciiArt("@#.", textFile.toFile()),
                "Existing file should not be overwritten");

        assertEquals("Original content", Files.readString(textFile),
                "Existing file content should remain unchanged");
    }

    @Test
    void testSaveAsciiArtWithMissingParentDirectory() {
        Path textFile = tempDirectory.resolve("missing").resolve("output.txt");

        assertThrows(IOException.class, () -> manager.saveAsciiArt("@#.", textFile.toFile()),
                "Missing parent directory should cause an exception");
    }

    private Path createImage(String fileName, String format) throws IOException {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, Color.RED.getRGB());

        Path imagePath = tempDirectory.resolve(fileName);

        assertTrue(ImageIO.write(image, format, imagePath.toFile()), "Test image should be created successfully");

        return imagePath;
    }
}