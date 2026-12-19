package social.benji.benji_backend_api.usermanagement.domain;

import lombok.Getter;

@Getter
public enum OtpChallengeStatus {
    CREATED("ایجاد شده"),
    VERIFIED("تایید شده"),
    EXPIRED("منقضی شده"),
    BLOCKED("مسدود شده");

    private final String value;

    OtpChallengeStatus(String value) {
        this.value = value;
    }

    public static OtpChallengeStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (OtpChallengeStatus item : OtpChallengeStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
