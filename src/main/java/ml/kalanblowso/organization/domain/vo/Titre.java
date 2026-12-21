package ml.kalanblowso.organization.domain.vo;

/**
 * Valeur objet représentant un titre (nom court) avec une longueur maximale.
 * Immuable.
 */
public record Titre(String nom) {

    private static final int MAX_TITRE_LENGTH = 130;

    public Titre {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (nom.length() > MAX_TITRE_LENGTH) {
            throw new IllegalArgumentException("La longueur du nom dépasse le maximum autorisé");
        }
    }

    @Override
    public String toString() {
        return nom;
    }
}
