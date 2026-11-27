package bg.sofia.uni.fmi.mjt.tavern.validation;

public final class NameValidator {

    private NameValidator() {
    }

    public static void validate(String name, String fieldName) {
        if (name == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
    }
}
