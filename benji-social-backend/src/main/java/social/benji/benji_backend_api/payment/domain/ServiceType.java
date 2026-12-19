package social.benji.benji_backend_api.payment.domain;

import lombok.Getter;

/**
 * The type of paid Benji service a payment transaction belongs to.
 *
 * <p>This is the generic, module-agnostic reference through which other business modules
 * (Lost &amp; Found, Expert Consultation, future services) integrate with Payment.
 * Payment never owns or inspects the lifecycle of the referenced business object.</p>
 */
@Getter
public enum ServiceType {

    /** Paid advertisement boosting a lost-pet report (Lost &amp; Found module). */
    LOST_PET_ADVERTISEMENT("آگهی گم شدن حیوان خانگی"),

    /** Paid expert consultation session (Expert Consultation module). */
    EXPERT_CONSULTATION("مشاوره تخصصی");

    private final String value;

    ServiceType(String value) {
        this.value = value;
    }

    public static ServiceType fromString(String input) {
        if (input == null) {
            return null;
        }

        for (ServiceType item : ServiceType.values()) {
            if (item.name().equalsIgnoreCase(input)
                    || item.value.equals(input)) {
                return item;
            }
        }

        return null;
    }
}
