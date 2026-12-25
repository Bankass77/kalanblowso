package ml.kalanblowso.examination.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record ExamCampaignId(UUID id) {

    public ExamCampaignId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ExamCampaignId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new ExamCampaignId(UUID.fromString(value));
    }

    public static ExamCampaignId of(UUID id) {
        return new ExamCampaignId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
