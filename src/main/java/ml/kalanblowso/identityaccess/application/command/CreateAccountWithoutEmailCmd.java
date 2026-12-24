package ml.kalanblowso.identityaccess.application.command;

import ml.kalanblowso.identityaccess.domain.vo.PersonRef;

public record CreateAccountWithoutEmailCmd(
        String firstName,
        String lastName,
        PersonRef personRef
) {
}
