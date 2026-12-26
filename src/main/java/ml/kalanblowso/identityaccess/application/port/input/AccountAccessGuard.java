package ml.kalanblowso.identityaccess.application.port.input;

import java.util.UUID;

public interface AccountAccessGuard {
    void assertCanReadLearner(String subject, UUID learnerId);
    void assertCanWriteLearnerAsStudent(String subject, UUID learnerId);
}
