package social.benji.benji_backend_api.pet.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.valueobject.PetSpecies;
import social.benji.benji_backend_api.pet.valueobject.PetStatus;

/**
 * State machine for pet profiles. All status transitions live here so the
 * {@link Pet} entity stays a plain persistence object; callers are services
 * only, never HTTP handlers directly.
 *
 * <p>Every method mutates the passed entity inside the caller's transaction;
 * the caller is responsible for persisting it.</p>
 */
@Service
public class PetLifecycleService {

    public Pet create(UUID ownerId, String name, PetSpecies species) {
        return Pet.builder()
                .id(UUID.randomUUID())
                .ownerId(ownerId)
                .name(name)
                .species(species)
                .status(PetStatus.ACTIVE)
                .build();
    }

    public void archive(Pet pet) {
        requireTransitionAllowed(pet);
        pet.setStatus(PetStatus.ARCHIVED);
        pet.setArchivedAt(Instant.now());
    }

    public void restore(Pet pet) {
        if (pet.getStatus() != PetStatus.ARCHIVED) {
            throw new IllegalStateException("Only archived pets can be restored");
        }
        pet.setStatus(PetStatus.ACTIVE);
        pet.setArchivedAt(null);
    }

    public void markDeceased(Pet pet) {
        requireTransitionAllowed(pet);
        pet.setStatus(PetStatus.DECEASED);
        pet.setDeceasedAt(Instant.now());
        pet.setArchivedAt(null);
    }

    /**
     * Profile marker only: does not touch Lost &amp; Found advertisements, which
     * own a separate state machine. Allowed from ACTIVE or FOUND (a found
     * stray that goes missing again).
     */
    public void markLost(Pet pet) {
        requireTransitionAllowed(pet);
        if (pet.getStatus() != PetStatus.ACTIVE && pet.getStatus() != PetStatus.FOUND) {
            throw new IllegalStateException("Only an active or found pet can be marked lost");
        }
        pet.setStatus(PetStatus.LOST);
        pet.setLostAt(Instant.now());
    }

    /** Allowed from LOST only; FOUND -> FOUND is idempotent (no timestamp churn). */
    public void markFound(Pet pet) {
        requireTransitionAllowed(pet);
        if (pet.getStatus() == PetStatus.FOUND) {
            return;
        }
        if (pet.getStatus() != PetStatus.LOST) {
            throw new IllegalStateException("Only a lost pet can be marked found");
        }
        pet.setStatus(PetStatus.FOUND);
        pet.setFoundAt(Instant.now());
    }

    /** Back to normal life after being reported lost/found; clears the markers. */
    public void markRecovered(Pet pet) {
        requireTransitionAllowed(pet);
        if (pet.getStatus() != PetStatus.LOST && pet.getStatus() != PetStatus.FOUND) {
            throw new IllegalStateException("Only a lost or found pet can return to active");
        }
        pet.setStatus(PetStatus.ACTIVE);
        pet.setLostAt(null);
        pet.setFoundAt(null);
    }

    /** Terminal: the profile becomes a permanent record and freezes. */
    public void markRehomed(Pet pet) {
        requireTransitionAllowed(pet);
        pet.setStatus(PetStatus.REHOMED);
        pet.setRehomedAt(Instant.now());
    }

    /**
     * Editable while active/archived/lost/found (owners may keep completing a
     * profile), frozen once deceased or rehomed because those become permanent
     * records.
     */
    public void ensureEditable(Pet pet) {
        if (pet.getStatus().isTerminal()) {
            throw new IllegalStateException(
                    "Pet is " + pet.getStatus().name().toLowerCase() + " and its profile can no longer change");
        }
    }

    private void requireTransitionAllowed(Pet pet) {
        if (pet.getStatus().isTerminal()) {
            throw new IllegalStateException("Pet is in a terminal status and its state can no longer change");
        }
    }
}
