package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.AuthenticateCmd;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

public interface AuthenticateAccountUseCase {
    AccountId authenticate(AuthenticateCmd cmd);
}
