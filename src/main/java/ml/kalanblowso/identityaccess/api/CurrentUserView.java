package ml.kalanblowso.identityaccess.api;

import java.util.List;
import java.util.UUID;

public record CurrentUserView(UUID accountId, String login, String role, List<ChildView> children) {
    public CurrentUserView {
        children = children == null ? List.of() : List.copyOf(children);
    }
}
