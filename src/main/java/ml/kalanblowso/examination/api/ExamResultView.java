package ml.kalanblowso.examination.api;

public record ExamResultView(
        String campaignId,
        String candidateId,
        String examCode,
        Double score
) {
}
