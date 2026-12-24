package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.CreateAccountCmd;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

public interface CreateAccountUseCase {
    AccountId create(CreateAccountCmd cmd);
}
