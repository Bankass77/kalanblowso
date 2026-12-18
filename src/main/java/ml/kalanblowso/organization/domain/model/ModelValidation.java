package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

import java.text.Normalizer;
import java.util.Objects;

public final class ModelValidation {
    private ModelValidation() {}

    public static Id requiredId(Id value, String field) {
        return Objects.requireNonNull(value, field + " est obligatoire");
    }

    public static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " est obligatoire");
        }
        return value.trim();
    }

    public static String optionalText(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }

    public static String normalizedName(String value, String field) {
        String required = requiredText(value, field);
        String nfc = Normalizer.normalize(required, Normalizer.Form.NFC);
        return nfc.replaceAll("\\s+", " ");
    }

    public static void validateCoordinates(Double latitude, Double longitude) {
        if ((latitude == null) != (longitude == null)) {
            throw new IllegalArgumentException(
                    "La latitude et la longitude doivent être renseignées ensemble");
        }
        if (latitude != null && (latitude < -90 || latitude > 90)) {
            throw new IllegalArgumentException("La latitude doit être comprise entre -90 et 90");
        }
        if (longitude != null && (longitude < -180 || longitude > 180)) {
            throw new IllegalArgumentException("La longitude doit être comprise entre -180 et 180");
        }
    }
}
