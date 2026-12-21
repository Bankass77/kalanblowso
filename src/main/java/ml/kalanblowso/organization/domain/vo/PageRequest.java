package ml.kalanblowso.organization.domain.vo;

import lombok.Getter;

/**
 * Paramètres de pagination pour les requêtes de listage.
 * Immuable et sans dépendance framework (architecture hexagonale stricte).
 */
@Getter
public final class PageRequest {

    private final int page;
    private final int size;

    private PageRequest(int page, int size) {
        this.page = page;
        this.size = size;
    }

    public static PageRequest of(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("La page doit être supérieure ou égale à 0");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("La taille doit être supérieure à 0");
        }
        if (size > 1000) {
            throw new IllegalArgumentException("La taille ne peut pas dépasser 1000");
        }
        return new PageRequest(page, size);
    }

    public static PageRequest defaultPage() {
        return new PageRequest(0, 20);
    }

    public int getOffset() {
        return page * size;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PageRequest that)) {
            return false;
        }
        return page == that.page && size == that.size;
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(page);
        result = 31 * result + Integer.hashCode(size);
        return result;
    }
}
