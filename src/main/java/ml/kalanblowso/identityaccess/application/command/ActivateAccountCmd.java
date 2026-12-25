package ml.kalanblowso.identityaccess.application.command;

public record ActivateAccountCmd(
        String invitationToken,
        String newPassword
) {
}
