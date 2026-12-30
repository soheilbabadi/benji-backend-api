package social.benji.benji_backend_api.pet.controller.dto;

import java.math.BigDecimal;
import java.util.UUID;

import social.benji.benji_backend_api.pet.domain.Breed;

/**
 * Breed lookup payload. The descriptive attributes are null for the MIXED and
 * UNKNOWN sentinel rows and for any breed absent from the source data.
 */
public record BreedResponse(
        UUID id,
        String name,
        boolean mixed,
        boolean unknown,
        String category,
        String demeanorCategory,
        BigDecimal demeanorValue,
        String description,
        String energyLevelCategory,
        BigDecimal energyLevelValue,
        String groomingFrequencyCategory,
        BigDecimal groomingFrequencyValue,
        Integer maxExpectancy,
        BigDecimal maxHeight,
        BigDecimal maxWeight,
        Integer minExpectancy,
        BigDecimal minHeight,
        BigDecimal minWeight,
        Integer popularity,
        String sheddingCategory,
        BigDecimal sheddingValue,
        String temperament,
        String trainabilityCategory,
        BigDecimal trainabilityValue) {

    public static BreedResponse from(Breed breed) {
        return new BreedResponse(
                breed.getId(),
                breed.getName(),
                breed.isMixed(),
                breed.isUnknown(),
                breed.getCategory(),
                breed.getDemeanorCategory(),
                breed.getDemeanorValue(),
                breed.getDescription(),
                breed.getEnergyLevelCategory(),
                breed.getEnergyLevelValue(),
                breed.getGroomingFrequencyCategory(),
                breed.getGroomingFrequencyValue(),
                breed.getMaxExpectancy(),
                breed.getMaxHeight(),
                breed.getMaxWeight(),
                breed.getMinExpectancy(),
                breed.getMinHeight(),
                breed.getMinWeight(),
                breed.getPopularity(),
                breed.getSheddingCategory(),
                breed.getSheddingValue(),
                breed.getTemperament(),
                breed.getTrainabilityCategory(),
                breed.getTrainabilityValue());
    }
}