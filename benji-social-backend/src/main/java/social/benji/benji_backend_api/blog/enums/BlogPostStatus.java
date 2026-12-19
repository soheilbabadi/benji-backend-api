package social.benji.benji_backend_api.blog.enums;

import lombok.Getter;

/**
 * Enum representing the status of a blog post.
 */
@Getter
public enum BlogPostStatus {
    DRAFT("پیش‌نویس"),
    PENDING_REVIEW("در انتظار بررسی"),
    PUBLISHED("منتشر شده"),
    ARCHIVED("بایگانی شده");

    private final String value;

    BlogPostStatus(String value) {
        this.value = value;
    }

    public static BlogPostStatus fromString(String input) {
        if (input == null) {
            return null;
        }

        for (BlogPostStatus item : BlogPostStatus.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
