package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de suppression d'une regle de compatibilite.
 */
public record SupprimerCompatibiliteTypeGeographiqueCmd(
        Id id
) {
}
