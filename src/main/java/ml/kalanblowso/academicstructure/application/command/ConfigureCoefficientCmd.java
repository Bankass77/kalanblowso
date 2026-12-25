package ml.kalanblowso.academicstructure.application.command;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Commande de configuration du coefficient d'une matiere dans un niveau de programme.
 */
public record ConfigureCoefficientCmd(
        UUID programmeId,
        UUID niveauId,
        UUID matiereId,
        BigDecimal coefficient
) {
}
