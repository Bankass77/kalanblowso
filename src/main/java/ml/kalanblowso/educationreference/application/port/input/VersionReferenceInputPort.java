package ml.kalanblowso.educationreference.application.port.input;

import ml.kalanblowso.educationreference.application.command.PublishReferenceVersionCmd;
import ml.kalanblowso.educationreference.application.port.output.ReferenceVersionRepository;
import ml.kalanblowso.educationreference.application.usecases.VersionReferenceUseCase;
import ml.kalanblowso.educationreference.domain.model.ReferenceVersion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class VersionReferenceInputPort implements VersionReferenceUseCase {

    private final ReferenceVersionRepository repository;

    public VersionReferenceInputPort(ReferenceVersionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void publierVersion(PublishReferenceVersionCmd cmd) {
        ReferenceVersion existant = repository.findById(cmd.id())
                .orElseThrow(() -> new IllegalArgumentException("Version introuvable : " + cmd.id()));

        if (existant.publiee()) {
            throw new IllegalArgumentException("Une version publiee est immuable");
        }

        ReferenceVersion nouvelle = new ReferenceVersion(
                cmd.id(), cmd.version(), true, java.time.Instant.now()
        );
        repository.save(nouvelle);
    }
}
