package bg.sofia.uni.fmi.mjt.asciiart;

record BrightnessRange(int min, int max) {

    private static final int MAX_BRIGHTNESS = 255;

    static BrightnessRange from(ImageCell[][] cells) {
        int min = cells[0][0].brightness();
        int max = min;

        for (ImageCell[] row : cells) {
            for (ImageCell cell : row) {
                min = Math.min(min, cell.brightness());
                max = Math.max(max, cell.brightness());
            }
        }

        return new BrightnessRange(min, max);
    }

    int stretch(int brightness) {
        if (min == max) {
            return brightness;
        }

        return (brightness - min) * MAX_BRIGHTNESS / (max - min);
    }
}