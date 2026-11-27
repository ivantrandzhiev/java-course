package bg.sofia.uni.fmi.mjt.parking.vehicle;

import java.util.Objects;

public final class LicensePlate {
    private final String value;

    private final static String CYRILLIC = "АВЕКМНОРСТУХ";
    private final static String LATIN = "ABEKMHOPCTYX";


    private LicensePlate(String value) {
        this.value = value;
    }

    private static boolean isValid(String plate) {
        int length = plate.length();

        if (length < 6 || length > 8) {
            return false;
        }

        int index = 0;

        while (index < length && isPlateLetter(plate.charAt(index))) {
            index++;
        }

        if (index < 1 || index > 2) {
            return false;
        }

        int digitCount = 0;

        while (index < length && plate.charAt(index) >= '0' && plate.charAt(index) <= '9') {
            digitCount++;
            index++;
        }

        if (digitCount != 4) {
            return false;
        }

        int letterCount = 0;

        while (index < length && isPlateLetter(plate.charAt(index))) {
            letterCount++;
            index++;
        }

        return letterCount >= 1 && letterCount <= 2 && index == length;
    }

    private static boolean isPlateLetter(char c) {
        return LATIN.indexOf(c) != -1;
    }

    public static LicensePlate parse(String text){

        if (text == null) {
            return null;
        }

        StringBuilder validLicense = new StringBuilder();

        for(char c : text.toCharArray()) {
            if(c == ' ' || c == '-') {
                continue;
            }

            char upper = Character.toUpperCase(c);
            int cyrillicIndex = CYRILLIC.indexOf(upper);
            if(cyrillicIndex >= 0){
                upper = LATIN.charAt(cyrillicIndex);
            }

            validLicense.append(upper);
        }

        return isValid(validLicense.toString()) ? new LicensePlate(validLicense.toString()) : null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof LicensePlate)) {
            return false;
        }

        LicensePlate other = (LicensePlate) obj;
        return value.equals(other.value);
    }

    @Override
    public String toString() {
        return this.value;
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
