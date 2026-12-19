package social.benji.benji_backend_api.lostfound.domain;

import lombok.Getter;

/** Mirrors the lost_found_report_reason DB enum. */
@Getter
public enum ReportReason {
    SPAM("هرزنامه"),
    FRAUD("کلاهبرداری"),
    INAPPROPRIATE_CONTENT("محتوای نامناسب"),
    WRONG_INFORMATION("اطلاعات نادرست"),
    PRIVATE_INFO_EXPOSED("افشای اطلاعات خصوصی"),
    DUPLICATE("آگهی تکراری"),
    OTHER("سایر");

    private final String value;

    ReportReason(String value) {
        this.value = value;
    }

    public static ReportReason fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ReportReason item : ReportReason.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
