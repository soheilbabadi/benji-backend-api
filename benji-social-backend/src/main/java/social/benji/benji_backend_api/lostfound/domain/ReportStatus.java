package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** Mirrors the lost_found_report_status DB enum. Reports are never deleted (audit trail). */
@Getter
public enum ReportStatus {
    OPEN("باز"),
    DISMISSED("رد شده"),
    ACTIONED("اقدام شده");

    private final String value;

    ReportStatus(String value) {
        this.value = value;
    }

    public static ReportStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ReportStatus item : ReportStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
