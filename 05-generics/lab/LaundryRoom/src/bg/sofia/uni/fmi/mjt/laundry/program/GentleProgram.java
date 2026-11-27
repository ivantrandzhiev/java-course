package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Garment;

public class GentleProgram implements WashProgram<Garment> {

    private static final int TEMPERATURE = 30;

    @Override
    public int getTemperature() {
        return TEMPERATURE;
    }

}