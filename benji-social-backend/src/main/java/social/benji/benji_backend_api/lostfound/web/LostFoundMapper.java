package social.benji.benji_backend_api.lostfound.web;

import org.springframework.stereotype.Component;
import social.benji.benji_backend_api.lostfound.domain.LostFoundAdvertisementEntity;
import social.benji.benji_backend_api.lostfound.repository.AdvertisementImageRepository;
import social.benji.benji_backend_api.lostfound.web.dto.LostFoundDtos.*;

import java.util.List;

/** Entity → DTO conversion. Public DTOs always mask the phone and drop owner/pet identifiers. */
@Component
class LostFoundMapper {

    private final AdvertisementImageRepository images;

    LostFoundMapper(AdvertisementImageRepository images) {
        this.images = images;
    }

    PublicAdvertisementDto toPublic(LostFoundAdvertisementEntity a) {
        return new PublicAdvertisementDto(
                a.getPublicId(), a.getAdvertisementType(), a.getStatus(), a.getSpecies(), a.getBreedId(),
                a.getAnimalName(), a.getSex(), a.getColor(), a.getDistinguishingCharacteristics(),
                a.getDescription(), a.getIncidentAt(), a.getCountry(), a.getCity(), a.getArea(),
                a.getLatitude(), a.getLongitude(), a.getLocationPrecision(), a.getContactMethod(),
                maskedContactPhone(a), a.getRewardAmountIrr(),
                a.getPublishedAt(), a.getExpiresAt(), a.getResolvedAt(),
                imageDtos(a.getPublicId()));
    }

    ManagedAdvertisementDto toManaged(LostFoundAdvertisementEntity a) {
        return new ManagedAdvertisementDto(
                a.getPublicId(), a.getAdvertisementType(), a.getStatus(), a.getPetId(), a.getSpecies(),
                a.getBreedId(), a.getAnimalName(), a.getSex(), a.getColor(),
                a.getDistinguishingCharacteristics(), a.getDescription(), a.getIncidentAt(),
                a.getCountry(), a.getCity(), a.getArea(), a.getLatitude(), a.getLongitude(),
                a.getLocationPrecision(), a.getContactMethod(), a.getContactPhoneE164(),
                a.getRewardAmountIrr(), a.isIncludeInSearch(), a.getPublishedAt(), a.getExpiresAt(),
                a.getResolvedAt(), a.getClosedAt(), a.getCreatedAt(), a.getUpdatedAt(), a.getVersion(),
                imageDtos(a.getPublicId()));
    }

    /** "+98912••••12" style mask used on ALL public DTOs. Never leaks the full number. */
    private static String maskedContactPhone(LostFoundAdvertisementEntity a) {
        String p = a.getContactPhoneE164();
        if (p == null || p.length() < 7) {
            return null;
        }
        return p.substring(0, Math.min(5, p.length() - 6)) + "•••" + p.substring(p.length() - 3);
    }

    /**
     * Image metadata rows are keyed by the advertisement's PUBLIC id: that is what
     * {@code AdvertisementImageService.upload()} persists and what the public image URL /
     * deletion paths look up. The internal PK is never stored in this column.
     */
    private List<ImageDto> imageDtos(java.util.UUID advertisementPublicId) {
        return images.findByAdvertisementIdOrderBySortOrderAsc(advertisementPublicId).stream()
                .map(i -> new ImageDto(i.getId(), i.getContentType(), i.getSizeBytes(), i.getSortOrder()))
                .toList();
    }

    LostFoundAdvertisementEntity fromCreate(CreateLostRequest r) {
        return LostFoundAdvertisementEntity.builder()
                .petId(r.petId()).species(r.species()).breedId(r.breedId()).animalName(r.animalName())
                .sex(r.sex() != null ? r.sex() : social.benji.benji_backend_api.lostfound.domain.AnimalSex.UNKNOWN)
                .color(r.color()).distinguishingCharacteristics(r.distinguishingCharacteristics())
                .description(r.description()).incidentAt(r.incidentAt()).country(r.country()).city(r.city())
                .area(r.area()).latitude(r.latitude()).longitude(r.longitude())
                .locationPrecision(r.locationPrecision() != null ? r.locationPrecision()
                        : social.benji.benji_backend_api.lostfound.domain.LocationPrecision.CITY)
                .contactMethod(r.contactMethod()).contactPhoneE164(r.contactPhoneE164())
                .rewardAmountIrr(r.rewardAmountIrr())
                .build();
    }

    LostFoundAdvertisementEntity fromCreate(CreateFoundRequest r) {
        return LostFoundAdvertisementEntity.builder()
                .species(r.species()).breedId(r.breedId()).animalName(r.animalName())
                .sex(r.sex() != null ? r.sex() : social.benji.benji_backend_api.lostfound.domain.AnimalSex.UNKNOWN)
                .color(r.color()).distinguishingCharacteristics(r.distinguishingCharacteristics())
                .description(r.description()).incidentAt(r.incidentAt()).country(r.country()).city(r.city())
                .area(r.area()).latitude(r.latitude()).longitude(r.longitude())
                .locationPrecision(r.locationPrecision() != null ? r.locationPrecision()
                        : social.benji.benji_backend_api.lostfound.domain.LocationPrecision.CITY)
                .contactMethod(r.contactMethod()).contactPhoneE164(r.contactPhoneE164())
                .build();
    }
}
