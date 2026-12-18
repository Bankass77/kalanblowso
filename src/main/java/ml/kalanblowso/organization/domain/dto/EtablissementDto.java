package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * DTO de lecture d'un etablissement.
 */
public record EtablissementDto(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        String adresse,
        Double latitude,
        Double longitude,
        Id typeEtablissementId,
        Id statutJuridiqueId,
        StatutEtablissement statut
) {
}
