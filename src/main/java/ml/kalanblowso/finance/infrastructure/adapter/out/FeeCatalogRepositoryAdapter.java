package ml.kalanblowso.finance.infrastructure.adapter.out;

import ml.kalanblowso.finance.application.port.output.FeeCatalogRepository;
import ml.kalanblowso.finance.domain.model.FeeCatalog;
import ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity.FeeCatalogEntity;
import ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.repository.FeeCatalogJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class FeeCatalogRepositoryAdapter implements FeeCatalogRepository {

    private final FeeCatalogJpaRepository jpaRepository;

    public FeeCatalogRepositoryAdapter(FeeCatalogJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<FeeCatalog> findById(UUID id) {
        return jpaRepository.findById(id).map(FeeCatalogEntity::toDomaine);
    }

    @Override
    public void save(FeeCatalog feeCatalog) {
        jpaRepository.save(new FeeCatalogEntity(
                feeCatalog.id(), feeCatalog.etablissementId(), feeCatalog.libelle(),
                feeCatalog.amount(), feeCatalog.actif()
        ));
    }
}
