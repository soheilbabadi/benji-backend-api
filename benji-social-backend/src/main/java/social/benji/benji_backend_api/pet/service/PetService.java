package social.benji.benji_backend_api.pet.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import social.benji.benji_backend_api.pet.domain.Breed;
import social.benji.benji_backend_api.pet.domain.Pet;
import social.benji.benji_backend_api.pet.valueobject.PetSex;
import social.benji.benji_backend_api.pet.valueobject.PetSpecies;
import social.benji.benji_backend_api.pet.domain.exception.PetErrors;
import social.benji.benji_backend_api.pet.repository.BreedRepository;
import social.benji.benji_backend_api.pet.repository.PetRepository;
import social.benji.benji_backend_api.pet.valueobject.PetStatus;

/**
 * Application service for pet identity management. Ownership is enforced here,
 * in the business layer — never trusted from controller-level checks alone. A
 * pet owned by someone else is reported as not found to prevent id enumeration.
 */
@Service
public class PetService {

    private final PetRepository petRepository;
    private final BreedRepository breedRepository;
    private final PetLifecycleService petLifecycle;

    public PetService(PetRepository petRepository, BreedRepository breedRepository,
                      PetLifecycleService petLifecycle) {
        this.petRepository = petRepository;
        this.breedRepository = breedRepository;
        this.petLifecycle = petLifecycle;
    }

    @Transactional
    public Pet create(UUID ownerId, String name, PetSpecies species, UUID breedId, PetSex sex,
                      java.time.LocalDate dateOfBirth, String color,
                      java.math.BigDecimal weightKg, String microchipNumber,
                      Boolean neutered, String coatColor,
                      String city, String bio) {
        validateFieldRules(name, dateOfBirth, weightKg, microchipNumber);
        validateBreedMatchesSpecies(breedId, species);

        Pet pet = petLifecycle.create(ownerId, normalizeName(name), species);
        pet.setBreedId(breedId);
        if (sex != null) {
            pet.setSex(sex);
        }
        pet.setDateOfBirth(dateOfBirth);
        pet.setColor(blankToNull(color));
        pet.setCurrentWeightKg(weightKg);
        pet.setMicrochipNumber(normalizeMicrochip(microchipNumber));
        pet.setNeutered(neutered);
        pet.setCoatColor(blankToNull(coatColor));
        pet.setCity(blankToNull(city));
        pet.setBio(blankToNull(bio));
        return petRepository.save(pet);
    }

    @Transactional(readOnly = true)
    public List<Pet> listMyPets(UUID ownerId, boolean includeArchived) {
        if (includeArchived) {
            return petRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
        }
        return petRepository.findByOwnerIdAndStatusOrderByCreatedAtDesc(
                ownerId, PetStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Pet getOwnedPet(UUID petId, UUID ownerId) {
        return petRepository.findByIdAndOwnerId(petId, ownerId)
                .orElseThrow(PetErrors::petNotFound);
    }

    @Transactional
    public Pet update(UUID petId, UUID ownerId, String name, UUID breedId, PetSex sex,
                      java.time.LocalDate dateOfBirth, String color,
                      java.math.BigDecimal weightKg, String microchipNumber,
                      Boolean neutered, String coatColor,
                      String city, String bio) {
        Pet pet = getOwnedPet(petId, ownerId);
        try {
            petLifecycle.ensureEditable(pet);
        } catch (IllegalStateException e) {
            throw PetErrors.invalidStatusTransition();
        }
        if (name != null) {
            validateFieldRules(name, null, null, null);
            pet.setName(normalizeName(name));
        }
        if (breedId != null) {
            validateBreedMatchesSpecies(breedId, pet.getSpecies());
            pet.setBreedId(breedId);
        }
        if (sex != null) {
            pet.setSex(sex);
        }
        if (dateOfBirth != null) {
            validateFieldRules(null, dateOfBirth, null, null);
            pet.setDateOfBirth(dateOfBirth);
        }
        if (color != null) {
            pet.setColor(blankToNull(color));
        }
        if (weightKg != null) {
            validateFieldRules(null, null, weightKg, null);
            pet.setCurrentWeightKg(weightKg);
        }
        if (microchipNumber != null) {
            validateFieldRules(null, null, null, microchipNumber);
            pet.setMicrochipNumber(normalizeMicrochip(microchipNumber));
        }
        if (neutered != null) {
            pet.setNeutered(neutered);
        }
        if (coatColor != null) {
            pet.setCoatColor(blankToNull(coatColor));
        }
        if (city != null) {
            pet.setCity(blankToNull(city));
        }
        if (bio != null) {
            pet.setBio(blankToNull(bio));
        }
        return pet;
    }

    @Transactional
    public void archive(UUID petId, UUID ownerId) {
        transition(getOwnedPet(petId, ownerId), petLifecycle::archive);
    }

    @Transactional
    public void restore(UUID petId, UUID ownerId) {
        transition(getOwnedPet(petId, ownerId), petLifecycle::restore);
    }

    @Transactional
    public void markDeceased(UUID petId, UUID ownerId) {
        transition(getOwnedPet(petId, ownerId), petLifecycle::markDeceased);
    }

    @Transactional(readOnly = true)
    public List<Breed> listBreeds(PetSpecies species) {
        return breedRepository.findBySpeciesOrderByNameAsc(species);
    }

    /** Shared ownership gate for the photo service. */
    @Transactional(readOnly = true)
    public Pet requireOwnedPet(UUID petId, UUID ownerId) {
        return getOwnedPet(petId, ownerId);
    }

    private void transition(Pet pet, java.util.function.Consumer<Pet> action) {
        try {
            action.accept(pet);
        } catch (IllegalStateException e) {
            throw PetErrors.invalidStatusTransition();
        }
    }

    private void validateFieldRules(String name, java.time.LocalDate dob,
                                    java.math.BigDecimal weight, String microchip) {
        if (name != null && normalizeName(name).isEmpty()) {
            throw PetErrors.invalidName();
        }
        if (dob != null && dob.isAfter(java.time.LocalDate.now())) {
            throw PetErrors.invalidDateOfBirth();
        }
        if (weight != null
                && (weight.signum() <= 0 || weight.compareTo(new java.math.BigDecimal("200")) >= 0)) {
            throw PetErrors.invalidWeight();
        }
        if (microchip != null) {
            String normalized = normalizeMicrochip(microchip);
            if (normalized != null && !normalized.matches("[A-Za-z0-9]{10,15}")) {
                throw PetErrors.invalidMicrochipNumber();
            }
        }
    }

    private void validateBreedMatchesSpecies(UUID breedId, PetSpecies species) {
        if (breedId == null) {
            return;
        }
        Breed breed = breedRepository.findById(breedId)
                .orElseThrow(PetErrors::invalidBreed);
        if (breed.getSpecies() != species) {
            throw PetErrors.invalidBreed();
        }
    }

    /** Collapse internal whitespace runs; Unicode names are fully supported. */
    private static String normalizeName(String raw) {
        return raw == null ? "" : raw.strip().replaceAll("\\s+", " ");
    }

    /** Microchip ids are digits or alphanumerics; strip spaces/dashes only. */
    private static String normalizeMicrochip(String raw) {
        String stripped = blankToNull(raw);
        return stripped == null ? null : stripped.replaceAll("[\\s-]", "");
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
