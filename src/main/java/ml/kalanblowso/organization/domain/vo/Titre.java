package ml.kalanblowso.organization.domain.vo;

/**
 * Valeur objet représentant un titre (nom court) avec une longueur maximale.
 * Immuable.
 */
public final class Titre {

    private final String nom;
    private static final int MAX_TITRE_LENGTH = 130;

    public Titre(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (nom.length() > MAX_TITRE_LENGTH) {
            throw new IllegalArgumentException("La longueur du nom dépasse le maximum autorisé");
        }
        this.nom = nom;
    }

    public static Titre of(String nom) {
        return new Titre(nom);
    }

    public String getNom() {
        return nom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Titre titre)) {
            return false;
        }
        return nom.equals(titre.nom);
    }

    @Override
    public int hashCode() {
        return nom.hashCode();
    }

    @Override
    public String toString() {
        return nom;
    }
}
