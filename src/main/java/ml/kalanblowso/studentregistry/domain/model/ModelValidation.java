package ml.kalanblowso.studentregistry.domain.model;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.text.Normalizer;
import java.util.Objects;

public final class ModelValidation {
    private ModelValidation() {}

    public static <T> T requiredId(T value, String field) {
        return Objects.requireNonNull(value, field + " est obligatoire");
    }

    public static Person requiredPerson(Person value, String field) {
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
}
