package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.CreateAccountCmd;
import ml.kalanblowso.identityaccess.application.command.CreateAccountWithoutEmailCmd;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

public interface CreateAccountUseCase {
    AccountId create(CreateAccountCmd cmd);
    /** IA-08b : username genere unique quand l'utilisateur n'a pas d'email. */
    AccountId createWithoutEmail(CreateAccountWithoutEmailCmd cmd);
}
