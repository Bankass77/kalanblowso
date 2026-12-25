package ml.kalanblowso.finance.application.port.output;

import ml.kalanblowso.finance.domain.model.FeeCatalog;

import java.util.Optional;
import java.util.UUID;

public interface FeeCatalogRepository {
    Optional<FeeCatalog> findById(UUID id);
    void save(FeeCatalog feeCatalog);
}
