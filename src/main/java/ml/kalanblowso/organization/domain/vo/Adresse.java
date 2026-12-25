package ml.kalanblowso.organization.domain.vo;

import java.util.Objects;

/**
 * Valeur objet représentant une adresse postale et de contact.
 * Immuable : une fois créée, son état ne peut plus être modifié.
 */
public final class Adresse {

    private final String rue;
    private final String ville;
    private final String code;
    private final String email;
    private final String phone;
    private final String fax;

    private Adresse(String rue, String ville, String code, String email, String phone, String fax) {
        this.rue = rue;
        this.ville = ville;
        this.code = code;
        this.email = email;
        this.phone = phone;
        this.fax = fax;
    }

    public static Adresse of(String rue, String ville, String code, Contact contact) {
        Objects.requireNonNull(rue, "La rue est obligatoire");
        Objects.requireNonNull(ville, "La ville est obligatoire");
        Contact c = contact == null ? new Contact(null, null, null) : contact;
        return new Adresse(rue, ville, code, c.email(), c.phone(), c.fax());
    }

    public String getRue() {
        return rue;
    }

    public String getVille() {
        return ville;
    }

    public String getCode() {
        return code;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getFax() {
        return fax;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Adresse adresse)) {
            return false;
        }
        return Objects.equals(rue, adresse.rue)
                && Objects.equals(ville, adresse.ville)
                && Objects.equals(code, adresse.code)
                && Objects.equals(email, adresse.email)
                && Objects.equals(phone, adresse.phone)
                && Objects.equals(fax, adresse.fax);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rue, ville, code, email, phone, fax);
    }

    @Override
    public String toString() {
        return rue + ", " + ville + " " + code;
    }

    /**
     * Coordonnees de contact optionnelles associees a une adresse.
     */
    public record Contact(String email, String phone, String fax) {
        public static Contact of(String email, String phone, String fax) {
            return new Contact(email, phone, fax);
        }
    }
}
