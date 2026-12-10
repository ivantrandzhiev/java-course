package bg.sofia.uni.fmi.mjt.asciiart;

record GridDimensions(int cellWidth, int cellHeight, int rows, int columns) {

    private static final int ASPECT_CORRECTION = 2;

    static GridDimensions from(int imageWidth, int imageHeight, int outputWidth) {
        int cellWidth = imageWidth / outputWidth;
        int cellHeight = cellWidth * ASPECT_CORRECTION;

        int rows = imageHeight / cellHeight;
        int columns = imageWidth / cellWidth;

        return new GridDimensions(cellWidth, cellHeight, rows, columns);
    }
}
