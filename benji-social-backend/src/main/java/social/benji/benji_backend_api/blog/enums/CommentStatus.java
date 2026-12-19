package social.benji.benji_backend_api.blog.enums;

import lombok.Getter;

/**
 * Enum representing the moderation status of a blog post comment.
 */
@Getter
public enum CommentStatus {
    PENDING("در انتظار بررسی"),
    APPROVED("تایید شده"),
    SPAM("هرزنامه"),
    DELETED("حذف شده");

    private final String value;

    CommentStatus(String value) {
        this.value = value;
    }

    public static CommentStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (CommentStatus item : CommentStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
