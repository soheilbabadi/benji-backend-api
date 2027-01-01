package social.benji.benji_backend_api.pet.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import social.benji.benji_backend_api.lostfound.domain.AdvertisementStatus;
import social.benji.benji_backend_api.lostfound.domain.AdvertisementType;
import social.benji.benji_backend_api.lostfound.domain.AnimalSex;
import social.benji.benji_backend_api.lostfound.domain.ContactMethod;
import social.benji.benji_backend_api.lostfound.domain.LocationPrecision;
import social.benji.benji_backend_api.lostfound.domain.LostFoundAdvertisementEntity;
import social.benji.benji_backend_api.lostfound.domain.Species;
import social.benji.benji_backend_api.lostfound.repository.LostFoundAdvertisementRepository;
import social.benji.benji_backend_api.lostfound.service.LostFoundAdvertisementService;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.domain.exception.PetErrors;
import social.benji.benji_backend_api.pet.repository.PetRepository;
import social.benji.benji_backend_api.pet.valueobject.PetStatus;
import social.benji.benji_backend_api.usermanagement.domain.User;
import social.benji.benji_backend_api.usermanagement.repository.UserRepository;

/**
 * Pet LOST lifecycle integration with the Lost &amp; Found module. Marking a pet
 * LOST flips the profile marker AND automatically creates the matching LOST
 * advertisement in the SAME transaction: either both persist or neither does, so
 * a pet can never be left marked LOST without its advertisement (and vice versa).
 *
 * <p>Concurrency: the pet row is locked (SELECT ... FOR UPDATE) before the
 * advertisement existence check, so concurrent markLost calls serialize — the
 * loser observes the winner's committed advertisement and skips creation. The
 * advertisement itself still enters the normal moderation (UNDER_REVIEW) flow;
 * nothing here publishes or pays for it.</p>
 *
 * <p>Boundary note: Lost &amp; Found must not read pet repositories directly
 * (see PetOwnershipPort), so this integration lives on the pet side and calls the
 * Lost &amp; Found application service. The user's mobile number is read through
 * the usermanagement repository — the only cross-module read here.</p>
 */
@Service
public class PetLostProfileService {

    private final PetRepository petRepository;
    private final PetLifecycleService petLifecycle;
    private final LostFoundAdvertisementRepository advertisements;
    private final LostFoundAdvertisementService lostFoundAdvertisements;
    private final UserRepository userRepository;

    public PetLostProfileService(PetRepository petRepository,
                                 PetLifecycleService petLifecycle,
                                 LostFoundAdvertisementRepository advertisements,
                                 LostFoundAdvertisementService lostFoundAdvertisements,
                                 UserRepository userRepository) {
        this.petRepository = petRepository;
        this.petLifecycle = petLifecycle;
        this.advertisements = advertisements;
        this.lostFoundAdvertisements = lostFoundAdvertisements;
        this.userRepository = userRepository;
    }

    /**
     * Marks an owned pet LOST and creates its automatic LOST advertisement.
     * Idempotent: a pet already in the LOST state (or one that already has a live
     * automatic advertisement) does not create another advertisement; the profile
     * state is simply confirmed.
     */
    @Transactional
    public void markLostAndCreateAdvertisement(UUID petId, UUID ownerId) {
        Pet pet = getOwnedPetForUpdate(petId, ownerId);
        if (pet.getStatus() == PetStatus.LOST) {
            return; // repeated request: nothing to do, no duplicate advertisement
        }
        try {
            petLifecycle.markLost(pet);
        } catch (IllegalStateException e) {
            throw PetErrors.invalidStatusTransition();
        }
        petRepository.save(pet);

        if (hasLiveAdvertisement(pet.getId())) {
            return; // a live advertisement already exists; keep it, create nothing
        }

        LostFoundAdvertisementEntity draft = buildAdvertisementDraft(pet, ownerId);
        if (draft == null) {
            throw PetErrors.lostAdvertisementDataIncomplete();
        }
        lostFoundAdvertisements.createLostForPet(ownerId, draft);
    }

    /**
     * Pet recovery: flips the profile back to ACTIVE and deactivates the
     * automatically created advertisement if it is still published. Manual
     * advertisements for the same pet are never touched.
     */
    @Transactional
    public void markRecoveredAndDeactivateAdvertisement(UUID petId, UUID ownerId) {
        Pet pet = getOwnedPetForUpdate(petId, ownerId);
        PetStatus previous = pet.getStatus();
        try {
            petLifecycle.markRecovered(pet);
        } catch (IllegalStateException e) {
            throw PetErrors.invalidStatusTransition();
        }
        petRepository.save(pet);

        if (previous == PetStatus.LOST) {
            lostFoundAdvertisements.deactivateAutoCreatedLostAdvertisement(petId, ownerId);
        }
    }

    // ----- helpers ---------------------------------------------------------

    /**
     * Loads the owned pet with a pessimistic write lock so concurrent lifecycle
     * transitions on the same pet serialize instead of racing the advertisement
     * existence check (ownership scoping stays inside the query).
     */
    private Pet getOwnedPetForUpdate(UUID petId, UUID ownerId) {
        return petRepository.findByIdAndOwnerIdForUpdate(petId, ownerId)
                .orElseThrow(PetErrors::petNotFound);
    }

    /** True when a LOST advertisement for this pet is still occupying its slot. */
    private boolean hasLiveAdvertisement(UUID petId) {
        return advertisements.findByPetIdOrderByCreatedAtDesc(petId).stream()
                .anyMatch(ad -> ad.getAdvertisementType() == AdvertisementType.LOST
                        && (ad.getStatus() == AdvertisementStatus.UNDER_REVIEW
                                || ad.getStatus() == AdvertisementStatus.PAYMENT_PENDING
                                || ad.getStatus() == AdvertisementStatus.PUBLISHED));
    }

    /**
     * Builds the advertisement draft from the pet profile and the owner's account.
     * Fields the pet profile cannot supply (country, incident area) are
     * deliberately NOT invented: a missing city or mobile number makes the draft
     * null and the caller fails the whole transition, because silently storing an
     * invalid advertisement is worse than refusing the request.
     */
    private LostFoundAdvertisementEntity buildAdvertisementDraft(Pet pet, UUID ownerId) {
        String city = pet.getCity();
        if (city == null || city.isBlank()) {
            return null;
        }
        User owner = userRepository.findById(ownerId).orElse(null);
        String phone = owner == null ? null : owner.getMobileNumber();
        if (phone == null || phone.isBlank()) {
            return null;
        }

        return LostFoundAdvertisementEntity.builder()
                .petId(pet.getId())
                .species(toSpecies(pet))
                .breedId(pet.getBreedId())
                .animalName(pet.getName())
                .sex(toAnimalSex(pet))
                .color(pet.getColor())
                .distinguishingCharacteristics(pet.getPhysicalDescription())
                .description(buildDescription(pet))
                .incidentAt(pet.getLostAt() != null ? pet.getLostAt() : Instant.now())
                .country(DEFAULT_COUNTRY)
                .city(city)
                .locationPrecision(LocationPrecision.CITY)
                .contactMethod(ContactMethod.PHONE)
                .contactPhoneE164(phone)
                .build();
    }

    private static Species toSpecies(Pet pet) {
        return switch (pet.getSpecies()) {
            case DOG -> Species.DOG;
            case CAT -> Species.CAT;
        };
    }

    private static AnimalSex toAnimalSex(Pet pet) {
        return switch (pet.getSex()) {
            case MALE -> AnimalSex.MALE;
            case FEMALE -> AnimalSex.FEMALE;
            case UNKNOWN -> AnimalSex.UNKNOWN;
        };
    }

    /** Owner-facing text assembled from the profile; never fabricates details. */
    private static String buildDescription(Pet pet) {
        StringBuilder sb = new StringBuilder();
        sb.append("This pet was reported missing by its owner through the Benji pet profile.");
        if (pet.getName() != null && !pet.getName().isBlank()) {
            sb.append(" Name: ").append(pet.getName().strip());
        }
        if (pet.getPhysicalDescription() != null && !pet.getPhysicalDescription().isBlank()) {
            sb.append(" ").append(pet.getPhysicalDescription().strip());
        }
        if (pet.getColor() != null && !pet.getColor().isBlank()) {
            sb.append(" Color: ").append(pet.getColor().strip());
        }
        if (pet.getMicrochipNumber() != null && !pet.getMicrochipNumber().isBlank()) {
            sb.append(" Microchip: ").append(pet.getMicrochipNumber().strip());
        }
        return sb.toString();
    }

    /**
     * The pet profile stores no country; advertisements require one. The product
     * is Iran-focused and the mobile default country code is 98, so "Iran" is the
     * only value that can be derived without inventing user data. Documented as an
     * assumption in the implementation report.
     */
    private static final String DEFAULT_COUNTRY = "Iran";
}