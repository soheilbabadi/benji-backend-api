package social.benji.benji_backend_api.usermanagement.service;

import java.util.Optional;

import social.benji.benji_backend_api.usermanagement.domain.User;
import social.benji.benji_backend_api.usermanagement.domain.UserStatus;

public interface UserService {

    /** An identity is usable only while ACTIVE and not soft-deleted. */
    static boolean isActive(User user) {
        return user != null && user.getStatus() == UserStatus.ACTIVE && user.getDeletedAt() == null;
    }

    Optional<User> findByEmail(String normalizedEmail);

    /** Creates an account for a verified email, optionally with a signup phone. */
    User registerWithVerifiedEmail(String normalizedEmail, String phone);

    Optional<User> findByMobile(String normalizedMobile);

    User registerWithVerifiedMobile(String normalizedMobile);

    User findById(java.util.UUID id);

    /** @deprecated email is now the login identifier and is not editable here. */
    @Deprecated
    User updateProfile(java.util.UUID userId, String firstName, String lastName, String email);

    void softDelete(java.util.UUID userId);
}
