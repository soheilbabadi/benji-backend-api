package social.benji.benji_backend_api.usermanagement.model;

import lombok.*;

/**
 * Legacy postal address. Intentionally NOT a JPA entity: the {@code addresses}
 * mapping was only reachable through the legacy {@link LegacyUser} graph, which
 * is no longer persisted. Kept as a plain value type.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

    private String id;

    private String street;

    private String street2;

    private String city;

    private String state;

    private String postalCode;

    private String country;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private LegacyUser user;
}
