package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.api.CurrentUserView;

import java.util.Optional;

public interface CurrentUserQueryUseCase {
    Optional<CurrentUserView> getCurrentUser(String subject);
}
