package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class EstablishmentPerimeterInputPort implements EstablishmentPerimeterApi {

    private final RoleAssignmentRepository roleAssignmentRepository;
    private final Clock clock;

    public EstablishmentPerimeterInputPort(RoleAssignmentRepository roleAssignmentRepository, Clock clock) {
        this.roleAssignmentRepository = roleAssignmentRepository;
        this.clock = clock;
    }

    @Override
    public void assertCanAccess(UUID accountId, String establishmentId) {
        Set<String> allowed = allowedEstablishmentIds(accountId);
        if (allowed.isEmpty()) {
            throw new AccessDeniedException("Aucun établissement connu pour ce compte");
        }
        String normalized = normalize(establishmentId);
        boolean ok = allowed.stream().anyMatch(a -> normalize(a).equals(normalized));
        if (!ok) {
            throw new EstablishmentPerimeterNotFoundException("Établissement introuvable");
        }
    }

    @Override
    public Set<String> allowedEstablishmentIds(UUID accountId) {
        LocalDate today = LocalDate.now(clock);
        return roleAssignmentRepository.findByAccountId(new AccountId(accountId)).stream()
                .filter(this::isActiveToday)
                .filter(this::isEtablissementScope)
                .map(RoleAssignment::scopeId)
                .collect(Collectors.toSet());
    }

    private boolean isActiveToday(RoleAssignment ra) {
        LocalDate today = LocalDate.now(clock);
        return !today.isBefore(ra.validFrom()) && (ra.validTo() == null || !today.isAfter(ra.validTo()));
    }

    private boolean isEtablissementScope(RoleAssignment ra) {
        return "ETABLISSEMENT".equalsIgnoreCase(ra.scopeType());
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toLowerCase(Locale.ROOT);
    }
}
