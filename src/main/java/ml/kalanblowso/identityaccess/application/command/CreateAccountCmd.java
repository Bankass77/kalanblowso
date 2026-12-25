package ml.kalanblowso.identityaccess.application.command;

import ml.kalanblowso.identityaccess.domain.vo.PersonRef;

public record CreateAccountCmd(
        String login,
        PersonRef personRef
) {
}
