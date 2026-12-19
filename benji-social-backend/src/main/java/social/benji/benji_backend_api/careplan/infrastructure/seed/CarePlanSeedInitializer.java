package social.benji.benji_backend_api.careplan.infrastructure.seed;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlan;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlanItem;
import social.benji.benji_backend_api.careplan.domain.valueobject.AgeGroup;
import social.benji.benji_backend_api.careplan.domain.valueobject.PetSpecies;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.CarePlanRepository;
import social.benji.benji_backend_api.reminder.domain.valueobject.IntervalUnit;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderType;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "app.careplan.seed.enabled",
        havingValue = "true",
        matchIfMissing = false
)
public class CarePlanSeedInitializer implements ApplicationRunner {

    private final CarePlanRepository carePlanRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        long count = carePlanRepository.count();
        if (count > 0) {
            log.info("Care plan seed skipped: {} templates already exist", count);
            return;
        }

        List<CarePlan> templates = List.of(
                template(
                        "Puppy Starter Plan",
                        "Essential care routine for puppies under 1 year",
                        PetSpecies.DOG,
                        AgeGroup.PUPPY,
                        item(ReminderType.VACCINATION, "Puppy vaccination booster",
                                "Core vaccines (DHPP, rabies) per vet schedule", 21, IntervalUnit.DAYS, 0),
                        item(ReminderType.DEWORMING, "Deworming",
                                "Monthly deworming for puppies", 30, IntervalUnit.DAYS, 1),
                        item(ReminderType.WEIGHT_CHECK, "Weekly weight check",
                                "Track growth weekly", 7, IntervalUnit.DAYS, 2),
                        item(ReminderType.VET_VISIT, "Vet wellness check",
                                "Monthly vet visit for first 6 months", 30, IntervalUnit.DAYS, 3)
                ),
                template(
                        "Adult Dog Wellness",
                        "Routine care for adult dogs (1-7 years)",
                        PetSpecies.DOG,
                        AgeGroup.ADULT,
                        item(ReminderType.VACCINATION, "Annual vaccination",
                                "Rabies and DHPP booster", 365, IntervalUnit.DAYS, 0),
                        item(ReminderType.DEWORMING, "Quarterly deworming",
                                "Deworming every 3 months", 90, IntervalUnit.DAYS, 1),
                        item(ReminderType.WEIGHT_CHECK, "Monthly weight check",
                                "Track weight monthly", 30, IntervalUnit.DAYS, 2),
                        item(ReminderType.VET_VISIT, "Annual vet checkup",
                                "Full wellness exam", 365, IntervalUnit.DAYS, 3),
                        item(ReminderType.GROOMING, "Bath and grooming",
                                "Regular grooming session", 30, IntervalUnit.DAYS, 4)
                ),
                template(
                        "Senior Dog Care",
                        "Enhanced care for senior dogs (7+ years)",
                        PetSpecies.DOG,
                        AgeGroup.SENIOR,
                        item(ReminderType.VACCINATION, "Annual vaccination",
                                "Per vet recommendation for seniors", 365, IntervalUnit.DAYS, 0),
                        item(ReminderType.VET_VISIT, "Bi-annual vet checkup",
                                "Twice-yearly wellness exam", 180, IntervalUnit.DAYS, 1),
                        item(ReminderType.WEIGHT_CHECK, "Monthly weight check",
                                "Monitor weight changes", 30, IntervalUnit.DAYS, 2),
                        item(ReminderType.DEWORMING, "Quarterly deworming",
                                "Deworming every 3 months", 90, IntervalUnit.DAYS, 3)
                ),
                template(
                        "Kitten Starter Plan",
                        "Essential care routine for kittens under 1 year",
                        PetSpecies.CAT,
                        AgeGroup.PUPPY,
                        item(ReminderType.VACCINATION, "Kitten vaccination booster",
                                "Core vaccines (FVRCP, rabies) per vet schedule", 21, IntervalUnit.DAYS, 0),
                        item(ReminderType.DEWORMING, "Deworming",
                                "Monthly deworming for kittens", 30, IntervalUnit.DAYS, 1),
                        item(ReminderType.WEIGHT_CHECK, "Weekly weight check",
                                "Track growth weekly", 7, IntervalUnit.DAYS, 2),
                        item(ReminderType.VET_VISIT, "Vet wellness check",
                                "Monthly vet visit for first 6 months", 30, IntervalUnit.DAYS, 3)
                ),
                template(
                        "Adult Cat Wellness",
                        "Routine care for adult cats (1-10 years)",
                        PetSpecies.CAT,
                        AgeGroup.ADULT,
                        item(ReminderType.VACCINATION, "Annual vaccination",
                                "FVRCP and rabies booster", 365, IntervalUnit.DAYS, 0),
                        item(ReminderType.DEWORMING, "Quarterly deworming",
                                "Deworming every 3 months", 90, IntervalUnit.DAYS, 1),
                        item(ReminderType.WEIGHT_CHECK, "Monthly weight check",
                                "Track weight monthly", 30, IntervalUnit.DAYS, 2),
                        item(ReminderType.VET_VISIT, "Annual vet checkup",
                                "Full wellness exam", 365, IntervalUnit.DAYS, 3),
                        item(ReminderType.GROOMING, "Brushing and grooming",
                                "Regular grooming session", 14, IntervalUnit.DAYS, 4)
                ),
                template(
                        "Senior Cat Care",
                        "Enhanced care for senior cats (10+ years)",
                        PetSpecies.CAT,
                        AgeGroup.SENIOR,
                        item(ReminderType.VACCINATION, "Annual vaccination",
                                "Per vet recommendation for seniors", 365, IntervalUnit.DAYS, 0),
                        item(ReminderType.VET_VISIT, "Bi-annual vet checkup",
                                "Twice-yearly wellness exam", 180, IntervalUnit.DAYS, 1),
                        item(ReminderType.WEIGHT_CHECK, "Monthly weight check",
                                "Monitor weight changes", 30, IntervalUnit.DAYS, 2),
                        item(ReminderType.DEWORMING, "Quarterly deworming",
                                "Deworming every 3 months", 90, IntervalUnit.DAYS, 3)
                )
        );

        templates.forEach(carePlanRepository::save);
        log.info("Care plan seed completed: created={} templates", templates.size());
    }

    private CarePlan template(
            String name,
            String description,
            PetSpecies species,
            AgeGroup ageGroup,
            CarePlanItem... items) {
        CarePlan carePlan = new CarePlan();
        carePlan.setId(UUID.randomUUID());
        carePlan.setName(name);
        carePlan.setDescription(description);
        carePlan.setSpecies(species);
        carePlan.setAgeGroup(ageGroup);
        carePlan.setActive(true);
        for (CarePlanItem item : items) {
            item.setCarePlan(carePlan);
            carePlan.getItems().add(item);
        }
        return carePlan;
    }

    private CarePlanItem item(
            ReminderType type,
            String title,
            String description,
            int intervalValue,
            IntervalUnit intervalUnit,
            int sortOrder) {
        CarePlanItem item = new CarePlanItem();
        item.setId(UUID.randomUUID());
        item.setType(type);
        item.setTitle(title);
        item.setDescription(description);
        item.setIntervalValue(intervalValue);
        item.setIntervalUnit(intervalUnit);
        item.setSortOrder(sortOrder);
        return item;
    }
}
