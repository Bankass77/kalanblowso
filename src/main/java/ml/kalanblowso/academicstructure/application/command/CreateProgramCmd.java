package ml.kalanblowso.academicstructure.application.command;

/**
 * Commande de creation d'un programme pedagogique local a un etablissement.
 */
public record CreateProgramCmd(
        String etablissementId,
        String code,
        String nom
) {
}
