package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.academicstructure.api.EstablishmentAccessDeniedException;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessNotFoundException;
import ml.kalanblowso.academicstructure.api.EstablishmentAccessPort;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EstablishmentAccessAdapter implements EstablishmentAccessPort {

    private final EstablishmentPerimeterApi establishmentPerimeterApi;

    public EstablishmentAccessAdapter(EstablishmentPerimeterApi establishmentPerimeterApi) {
        this.establishmentPerimeterApi = establishmentPerimeterApi;
    }

    @Override
    public void assertCanAccess(UUID accountId, String establishmentId) {
        try {
            establishmentPerimeterApi.assertCanAccess(accountId, establishmentId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            throw new EstablishmentAccessNotFoundException(e.getMessage());
        } catch (AccessDeniedException e) {
            throw new EstablishmentAccessDeniedException(e.getMessage());
        }
    }
}
