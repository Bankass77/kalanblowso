package ml.kalanblowso.identityaccess.api;

import java.util.UUID;

public interface AccountAccessGuard {
    void assertCanReadLearner(String subject, UUID learnerId);
    void assertCanWriteLearnerAsStudent(String subject, UUID learnerId);
}
