package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

public class LocalFileSystemImageManager implements FileSystemImageManager {

    private static final Set<String> SUPPORTED_FORMATS = Set.of("JPEG", "PNG", "BMP");

    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("Image file must not be null");
        }

        if (!imageFile.isFile()) {
            throw new IOException("Image file does not exist or is not a regular file");
        }

        try (ImageInputStream input = ImageIO.createImageInputStream(imageFile)) {
            if (input == null) {
                throw new IOException("Could not open image input stream");
            }

            return readImage(input);
        }
    }

    private static BufferedImage readImage(ImageInputStream input) throws IOException {
        Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

        if (!readers.hasNext()) {
            throw new IOException("Image format could not be recognized");
        }

        ImageReader reader = readers.next();

        try {
            String format = reader.getFormatName().toUpperCase(Locale.ROOT);

            if (!SUPPORTED_FORMATS.contains(format)) {
                throw new IOException("Unsupported image format: " + format);
            }

            reader.setInput(input);

            return reader.read(0);
        } finally {
            reader.dispose();
        }
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("Images directory must not be null");
        }

        if (!imagesDirectory.isDirectory()) {
            throw new IOException("Path does not exist or is not a directory");
        }

        File[] files = imagesDirectory.listFiles();

        if (files == null) {
            throw new IOException("Could not access directory contents");
        }

        List<BufferedImage> images = new ArrayList<>();

        for (File file : files) {
            if (!file.isDirectory()) {
                images.add(loadImage(file));
            }
        }

        return images;
    }

    @Override
    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null) {
            throw new IllegalArgumentException("ASCII art must not be null");
        }

        if (textFile == null) {
            throw new IllegalArgumentException("Text file must not be null");
        }

        Files.writeString(textFile.toPath(), asciiArt, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
    }
}
