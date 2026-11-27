package bg.sofia.uni.fmi.mjt.laundry.program;

import bg.sofia.uni.fmi.mjt.laundry.garment.Cotton;

public class CottonProgram implements WashProgram<Cotton> {

    private static final int TEMPERATURE = 90;

    @Override
    public int getTemperature() {
        return TEMPERATURE;
    }
}
