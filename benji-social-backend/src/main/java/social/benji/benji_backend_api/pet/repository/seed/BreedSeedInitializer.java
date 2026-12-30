package social.benji.benji_backend_api.pet.repository.seed;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import social.benji.benji_backend_api.pet.domain.Breed;
import social.benji.benji_backend_api.pet.repository.BreedRepository;
import social.benji.benji_backend_api.pet.valueobject.PetSpecies;

/**
 * Seeds the breeds lookup table from {@code db/changelog/seed/dogBreed-seed.csv}.
 *
 * <p>This replaces the Liquibase seed, which cannot run while Liquibase is
 * disabled in the dev profile. The CSV is the same file the Liquibase changeSet
 * loaded, including its pre-computed UUID v5 ids (derived from the breed name),
 * so the two paths produce identical rows.</p>
 *
 * <p>Idempotent: the runner skips entirely once any breed row exists, so a second
 * startup neither duplicates rows nor collides on the primary key. Disable with
 * {@code app.breed-seed.enabled=false}.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(
        name = "app.breed-seed.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class BreedSeedInitializer implements ApplicationRunner {

    private static final String SEED_CSV = "db/changelog/seed/dogBreed-seed.csv";

    /** Sentinel ids, matching the Liquibase seed so both paths agree. */
    private static final UUID DOG_MIXED = UUID.fromString("0f8a1b2c-3d4e-5f60-7182-93a4b5c6d7e8");
    private static final UUID DOG_UNKNOWN = UUID.fromString("1e9b2c3d-4f50-6a71-8293-a4b5c6d7e8f9");
    private static final UUID CAT_MIXED = UUID.fromString("2fac3d4e-5a61-7b82-93a4-b5c6d7e8f90a");
    private static final UUID CAT_UNKNOWN = UUID.fromString("3ebd4e5f-6b72-8c93-a4b5-c6d7e8f90a1b");

    private final BreedRepository breedRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        long existing = breedRepository.count();
        if (existing > 0) {
            log.info("Breed seed skipped: {} breed rows already present", existing);
            return;
        }

        List<Breed> breeds = new ArrayList<>(readCsvBreeds());
        breeds.addAll(sentinelBreeds());
        breedRepository.saveAll(breeds);
        log.info("Breed seed complete: {} rows inserted ({} from CSV + 4 sentinels)",
                breeds.size(), breeds.size() - 4);
    }

    /**
     * The MIXED and UNKNOWN options the pet form needs. Breed.java documents these
     * as seeded rows so the form always has an honest choice without nullable
     * columns; they carry no descriptive attributes.
     */
    private List<Breed> sentinelBreeds() {
        Instant now = Instant.now();
        return List.of(
                Breed.builder().id(DOG_MIXED).species(PetSpecies.DOG).name("Mixed")
                        .mixed(true).unknown(false).createdAt(now).build(),
                Breed.builder().id(DOG_UNKNOWN).species(PetSpecies.DOG).name("Unknown")
                        .mixed(false).unknown(true).createdAt(now).build(),
                Breed.builder().id(CAT_MIXED).species(PetSpecies.CAT).name("Mixed")
                        .mixed(true).unknown(false).createdAt(now).build(),
                Breed.builder().id(CAT_UNKNOWN).species(PetSpecies.CAT).name("Unknown")
                        .mixed(false).unknown(true).createdAt(now).build());
    }

    private List<Breed> readCsvBreeds() {
        List<Breed> breeds = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(SEED_CSV);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false; // header
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }
                breeds.add(parse(line));
            }
        } catch (IOException e) {
            // A missing or unreadable seed file must not stop the application from
            // starting; breeds are reference data, not a boot dependency.
            log.warn("Breed seed skipped: could not read {}", SEED_CSV, e);
            return List.of();
        }
        return breeds;
    }

    /**
     * Parses one CSV line. Fields are comma-separated with RFC 4180 quoting; the
     * description field contains embedded commas, so a plain split would corrupt
     * every row.
     */
    private Breed parse(String line) {
        List<String> f = splitCsv(line);
        return Breed.builder()
                .id(UUID.fromString(f.get(0)))
                .species(PetSpecies.valueOf(f.get(1)))
                .name(f.get(2))
                .mixed(Boolean.parseBoolean(f.get(3)))
                .unknown(Boolean.parseBoolean(f.get(4)))
                .category(blankToNull(f.get(5)))
                .demeanorCategory(blankToNull(f.get(6)))
                .demeanorValue(decimal(f.get(7)))
                .description(blankToNull(f.get(8)))
                .energyLevelCategory(blankToNull(f.get(9)))
                .energyLevelValue(decimal(f.get(10)))
                .groomingFrequencyCategory(blankToNull(f.get(11)))
                .groomingFrequencyValue(decimal(f.get(12)))
                .maxExpectancy(integer(f.get(13)))
                .maxHeight(decimal(f.get(14)))
                .maxWeight(decimal(f.get(15)))
                .minExpectancy(integer(f.get(16)))
                .minHeight(decimal(f.get(17)))
                .minWeight(decimal(f.get(18)))
                .popularity(integer(f.get(19)))
                .sheddingCategory(blankToNull(f.get(20)))
                .sheddingValue(decimal(f.get(21)))
                .temperament(blankToNull(f.get(22)))
                .trainabilityCategory(blankToNull(f.get(23)))
                .trainabilityValue(decimal(f.get(24)))
                .createdAt(Instant.now())
                .build();
    }

    /** RFC 4180 splitting: quoted fields may contain commas and escaped quotes. */
    private static List<String> splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static BigDecimal decimal(String value) {
        String trimmed = blankToNull(value);
        return trimmed == null ? null : new BigDecimal(trimmed);
    }

    private static Integer integer(String value) {
        String trimmed = blankToNull(value);
        return trimmed == null ? null : Integer.valueOf(trimmed);
    }
}