package ml.kalanblowso.organization.domain.vo;

import java.util.Collections;
import java.util.List;

/**
 * Résultat paginé d'une requête de listage.
 * Immuable et sans dépendance framework.
 */
public final class PageResult<T> {

    private final List<T> content;
    private final long total;
    private final int page;
    private final int size;
    private final int totalPages;

    private PageResult(List<T> content, long total, int page, int size) {
        this.content = content != null ? content : Collections.emptyList();
        this.total = total;
        this.page = page;
        this.size = size;
        this.totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
    }

    public static <T> PageResult<T> of(List<T> content, long total, int page, int size) {
        return new PageResult<>(content, total, page, size);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(Collections.emptyList(), 0, page, size);
    }

    public List<T> getContent() {
        return content;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return page == 0;
    }

    public boolean isLast() {
        return page >= totalPages - 1;
    }

    public boolean hasNext() {
        return page < totalPages - 1;
    }

    public boolean hasPrevious() {
        return page > 0;
    }
}
