package social.benji.benji_backend_api.usermanagement.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.usermanagement.domain.User;
import social.benji.benji_backend_api.usermanagement.domain.UserRole;
import social.benji.benji_backend_api.usermanagement.domain.UserStatus;
import social.benji.benji_backend_api.usermanagement.repository.UserRepository;

@Service
public class DefaultUserService implements UserService {

    private final UserRepository userRepository;
    private final UserAvatarService userAvatarService;

    public DefaultUserService(UserRepository userRepository, UserAvatarService userAvatarService) {
        this.userRepository = userRepository;
        this.userAvatarService = userAvatarService;
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(java.util.UUID id) {
        return userRepository.findById(id)
                .filter(UserService::isActive)
                .orElseThrow(BenjiCustomException.AuthenticationFailedException::new);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<User> findByEmail(String normalizedEmail) {
        return userRepository.findLiveByEmail(normalizedEmail);
    }

    @Override
    @Transactional
    public User registerWithVerifiedEmail(String normalizedEmail, String phone) {
        // Concurrent signups for the same address settle on the unique email index;
        // the loser adopts the winner's row.
        boolean createdHere = false;
        User user;
        try {
            user = userRepository.saveAndFlush(User.builder()
                    .id(java.util.UUID.randomUUID())
                    .email(normalizedEmail)
                    .emailVerified(true)
                    .phone(phone == null || phone.isBlank() ? null : phone.trim())
                    .status(UserStatus.ACTIVE)
                    .role(UserRole.USER)
                    .build());
            createdHere = true;
        } catch (DataIntegrityViolationException e) {
            user = userRepository.findLiveByEmail(normalizedEmail)
                    .orElseThrow(BenjiCustomException.EmailAlreadyInUseException::new);
        }
        if (createdHere) {
            seedDefaultAvatar(user);
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Optional<User> findByMobile(String normalizedMobile) {
        return userRepository.findLiveByMobile(normalizedMobile);
    }

    @Override
    @Transactional
    public User registerWithVerifiedMobile(String normalizedMobile) {
        // Concurrent registrations for the same number are settled by the DB unique
        // constraint; the loser simply adopts the winner's row.
        boolean createdHere = false;
        User user;
        try {
            user = userRepository.saveAndFlush(User.builder()
                    .id(java.util.UUID.randomUUID())
                    .mobileNumber(normalizedMobile)
                    .mobileVerified(true)
                    .status(UserStatus.ACTIVE)
                    .role(UserRole.USER)
                    .build());
            createdHere = true;
        } catch (DataIntegrityViolationException e) {
            user = userRepository.findLiveByMobile(normalizedMobile)
                    .orElseThrow(BenjiCustomException.AuthenticationFailedException::new);
        }
        if (createdHere) {
            seedDefaultAvatar(user);
        }
        return user;
    }

    /**
     * Brand-new accounts get the default picsum avatar so they always have a
     * picture; they can replace it via the avatar API. Any failure is swallowed
     * so seeding never breaks registration.
     */
    private void seedDefaultAvatar(User user) {
        try {
            userAvatarService.assignDefaultAvatar(user.getId());
        } catch (RuntimeException ignored) {
            // seeding must never break registration
        }
    }

    @Override
    @Transactional
    @Deprecated
    public User updateProfile(java.util.UUID userId, String firstName, String lastName, String email) {
        User user = findById(userId);
        if (firstName != null) {
            user.setFirstName(firstName.isBlank() ? null : firstName.trim());
        }
        if (lastName != null) {
            user.setLastName(lastName.isBlank() ? null : lastName.trim());
        }
        // Email is the login identifier and must not be changed through the profile.
        if (email != null && !email.isBlank()) {
            throw new BenjiCustomException.EmailReadOnlyException();
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void softDelete(java.util.UUID userId) {
        findById(userId);
        userRepository.softDeleteById(userId, java.time.Instant.now());
    }
}
