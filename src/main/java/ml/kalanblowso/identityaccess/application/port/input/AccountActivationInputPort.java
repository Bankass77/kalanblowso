package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.command.ActivateAccountCmd;
import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.usecases.AccountActivationUseCase;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Transactional
public class AccountActivationInputPort implements AccountActivationUseCase {

    static final Duration INVITATION_TTL = Duration.ofHours(72);

    private static final String INVALID_INVITATION = "invitation invalide ou expiree";

    private final AccountRepository accountRepository;
    private final AccountCredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public AccountActivationInputPort(AccountRepository accountRepository,
                                      AccountCredentialRepository credentialRepository,
                                      PasswordEncoder passwordEncoder,
                                      Clock clock) {
        this.accountRepository = accountRepository;
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    public String issueInvitation(AccountId accountId) {
        accountRepository.findById(accountId)
                .filter(account -> account.status() == AccountStatus.INVITED)
                .orElseThrow(() -> new IllegalArgumentException("compte introuvable ou non invitable"));
        String token = generateToken();
        Instant expiresAt = clock.instant().plus(INVITATION_TTL);
        AccountCredential credential = credentialRepository.findByAccountId(accountId)
                .map(existing -> existing.withInvitation(hash(token), expiresAt))
                .orElseGet(() -> AccountCredential.invited(accountId, hash(token), expiresAt));
        credentialRepository.save(credential);
        return token;
    }

    @Override
    public void activate(ActivateAccountCmd cmd) {
        String newPassword = cmd.newPassword();
        String invitationToken = cmd.invitationToken();
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire");
        }
        if (invitationToken == null || invitationToken.isBlank()) {
            throw new IllegalArgumentException(INVALID_INVITATION);
        }
        AccountCredential credential = credentialRepository
                .findByInvitationTokenHash(hash(invitationToken))
                .orElseThrow(() -> new IllegalArgumentException(INVALID_INVITATION));
        if (credential.invitationExpiresAt() == null || !clock.instant().isBefore(credential.invitationExpiresAt())) {
            throw new IllegalArgumentException(INVALID_INVITATION);
        }
        credentialRepository.save(credential.withPasswordHash(passwordEncoder.encode(newPassword)));
        accountRepository.findById(credential.accountId())
                .ifPresent(account -> accountRepository.save(account.withStatus(AccountStatus.ACTIVE)));
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
