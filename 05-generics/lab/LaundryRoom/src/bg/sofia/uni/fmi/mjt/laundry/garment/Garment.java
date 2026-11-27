package bg.sofia.uni.fmi.mjt.laundry.garment;

public abstract class Garment {

    private final String brand;
    private final double weightKg;
    private boolean clean;

    public Garment(String brand, double weightKg) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be null or blank");
        }

        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be a positive finite number");
        }

        this.brand = brand;
        this.weightKg = weightKg;
    }

    public String getBrand() {
        return brand;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public boolean isClean() {
        return clean;
    }

    public void markClean() {
        clean = true;
    }
}