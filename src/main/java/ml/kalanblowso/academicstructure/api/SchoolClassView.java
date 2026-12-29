package ml.kalanblowso.academicstructure.api;

import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.UUID;

/**
 * Vue publique d'une classe (donnees exposees via l'API REST).
 */
public record SchoolClassView(
        SchoolClassId id,
        UUID etablissementId,
        String codeClasse,
        int niveauOrdre,
        boolean actif,
        UUID schoolYearId
) {
    public String idString() {
        return id.getId().toString();
    }
}
