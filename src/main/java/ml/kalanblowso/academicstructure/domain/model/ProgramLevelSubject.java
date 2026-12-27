package ml.kalanblowso.academicstructure.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Liaison entre un niveau de programme et une matiere, avec son coefficient.
 * Le coefficient est strictement positif.
 */
public record ProgramLevelSubject(
        UUID id,
        UUID programLevelId,
        UUID subjectId,
        BigDecimal coefficient
) {
    public ProgramLevelSubject {
        if (programLevelId == null) {
            throw new IllegalArgumentException("Le niveau est obligatoire");
        }
        if (subjectId == null) {
            throw new IllegalArgumentException("La matiere est obligatoire");
        }
        if (coefficient == null || coefficient.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le coefficient doit etre strictement positif");
        }
    }
}
