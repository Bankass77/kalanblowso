package ml.kalanblowso.educationreference.application.usecases;

import ml.kalanblowso.educationreference.application.command.PublishReferenceVersionCmd;

/**
 * Cas d'usage de versioning des referentiels.
 */
public interface VersionReferenceUseCase {
    void publierVersion(PublishReferenceVersionCmd cmd);
}
