package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.api.ChildView;
import ml.kalanblowso.identityaccess.api.CurrentUserView;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.studentregistry.api.StudentRegistryFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CurrentUserQueryInputPort implements CurrentUserQueryUseCase {

    private final AccountRepository accountRepository;
    private final RoleAssignmentRepository roleAssignmentRepository;
    private final StudentRegistryFacade studentRegistryFacade;

    public CurrentUserQueryInputPort(AccountRepository accountRepository,
                                     RoleAssignmentRepository roleAssignmentRepository,
                                     StudentRegistryFacade studentRegistryFacade) {
        this.accountRepository = accountRepository;
        this.roleAssignmentRepository = roleAssignmentRepository;
        this.studentRegistryFacade = studentRegistryFacade;
    }

    @Override
    public Optional<CurrentUserView> getCurrentUser(String subject) {
        UUID accountUuid;
        try {
            accountUuid = UUID.fromString(subject);
        } catch (Exception e) {
            return Optional.empty();
        }
        AccountId accountId = new AccountId(accountUuid);
        return accountRepository.findById(accountId).map(account -> toView(accountId, account));
    }

    private CurrentUserView toView(AccountId accountId, Account account) {
        String role = roleAssignmentRepository.findByAccountId(accountId).stream()
                .map(RoleAssignment::role)
                .findFirst()
                .orElse("NONE");
        List<ChildView> children = List.of();
        if (account.personRef() != null && account.personRef().id() != null && account.personRef().type() != null) {
            children = studentRegistryFacade.findLearnersForGuardian(account.personRef().type(), account.personRef().id())
                    .stream()
                    .map(l -> new ChildView(l.id(), l.matricule(), l.actif()))
                    .toList();
        }
        return new CurrentUserView(accountId.getId(), account.login(), role, children);
    }
}
