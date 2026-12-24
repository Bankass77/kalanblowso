package ml.kalanblowso.progression.application.port.output;

import ml.kalanblowso.progression.domain.model.ClassCouncil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClassCouncilRepository {
    Optional<ClassCouncil> findById(UUID id);
    boolean existsById(UUID id);
    void save(ClassCouncil council);
    List<ClassCouncil> findByCampaignId(UUID campaignId);
}
