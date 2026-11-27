package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

public interface WashProgram<G extends Garment> {

    int getTemperature();

    default void wash(G garment) {
        if (garment == null) {
            throw new IllegalArgumentException("Garment cannot be null");
        }

        garment.markClean();
    }
}
