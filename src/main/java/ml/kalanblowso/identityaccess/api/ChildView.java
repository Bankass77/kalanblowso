package ml.kalanblowso.identityaccess.api;

import java.util.UUID;

public record ChildView(UUID learnerId, String matricule, boolean actif) {
}
