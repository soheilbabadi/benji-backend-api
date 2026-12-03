package social.benji.benji_backend_api.checkin;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import social.benji.benji_backend_api.checkin.api.dto.SymptomTrendResponse;
import social.benji.benji_backend_api.checkin.application.impl.SymptomLifeRecordCreator;
import social.benji.benji_backend_api.checkin.application.impl.SymptomServiceImpl;
import social.benji.benji_backend_api.checkin.domain.entity.Symptom;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomSeverity;
import social.benji.benji_backend_api.checkin.domain.valueobject.SymptomType;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.DailyCheckInRepository;
import social.benji.benji_backend_api.checkin.infrastructure.persistence.repository.SymptomRepository;
import social.benji.benji_backend_api.exception.BenjiCustomException;
import social.benji.benji_backend_api.pet.service.PetService;
import social.benji.benji_backend_api.weight.domain.valueobject.ChartPeriod;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SymptomTrendTest {
    private SymptomRepository repository;
    private SymptomServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(SymptomRepository.class);
        service = new SymptomServiceImpl(repository, mock(DailyCheckInRepository.class),
                mock(PetService.class), mock(SymptomLifeRecordCreator.class));
    }

    @Test
    void dailyTrendBucketsSortsTypesAndRanksTotals() {
        UUID petId = UUID.randomUUID();
        OffsetDateTime from = OffsetDateTime.of(2026, 12, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime to = from.plusDays(2);
        when(repository.findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(petId, from, to))
                .thenReturn(List.of(
                        symptom(petId, SymptomType.VOMITING, from.plusHours(1)),
                        symptom(petId, SymptomType.COUGH, from.plusHours(2)),
                        symptom(petId, SymptomType.VOMITING, from.plusDays(1).plusHours(1))));

        SymptomTrendResponse trend = service.getTrend(
                petId, UUID.randomUUID(), from, to, ChartPeriod.DAILY);

        assertThat(trend.points()).hasSize(3);
        assertThat(trend.points().get(0).periodLabel()).isEqualTo("2026-12-01");
        assertThat(trend.points().get(0).type()).isEqualTo(SymptomType.COUGH);
        assertThat(trend.totalCountByType().get(SymptomType.VOMITING)).isEqualTo(2L);
        assertThat(trend.mostFrequentTypes()).startsWith(SymptomType.VOMITING);
    }

    @Test
    void weeklyTrendUsesIsoMondayAndMonthlyTrendUsesMonthStart() {
        UUID petId = UUID.randomUUID();
        OffsetDateTime from = OffsetDateTime.of(2026, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime to = OffsetDateTime.of(2026, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Symptom midweek = symptom(petId, SymptomType.DIARRHEA,
                OffsetDateTime.of(2026, 1, 7, 12, 0, 0, 0, ZoneOffset.UTC));
        Symptom later = symptom(petId, SymptomType.LIMPING,
                OffsetDateTime.of(2026, 2, 10, 12, 0, 0, 0, ZoneOffset.UTC));
        when(repository.findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(petId, from, to))
                .thenReturn(List.of(midweek, later));

        SymptomTrendResponse weekly = service.getTrend(
                petId, UUID.randomUUID(), from, to, ChartPeriod.WEEKLY);
        SymptomTrendResponse monthly = service.getTrend(
                petId, UUID.randomUUID(), from, to, ChartPeriod.MONTHLY);

        assertThat(weekly.points()).extracting(point -> point.periodLabel())
                .containsExactly("2026-W02", "2026-W07");
        assertThat(monthly.points()).extracting(point -> point.periodLabel())
                .containsExactly("2026-01", "2026-02");
    }

    @Test
    void trendRejectsReversedAndOverYearRanges() {
        UUID petId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        assertThatThrownBy(() -> service.getTrend(petId, UUID.randomUUID(),
                now, now.minusDays(1), ChartPeriod.DAILY))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
        assertThatThrownBy(() -> service.getTrend(petId, UUID.randomUUID(),
                now.minusYears(2), now, ChartPeriod.DAILY))
                .isInstanceOf(BenjiCustomException.ValidationException.class);
        verify(repository, never()).findByPetIdAndRecordedAtBetweenOrderByRecordedAtAsc(any(), any(), any());
    }

    private Symptom symptom(UUID petId, SymptomType type, OffsetDateTime recordedAt) {
        Symptom symptom = new Symptom();
        symptom.setId(UUID.randomUUID());
        symptom.setPetId(petId);
        symptom.setOwnerId(UUID.randomUUID());
        symptom.setType(type);
        symptom.setSeverity(SymptomSeverity.MILD);
        symptom.setRecordedAt(recordedAt);
        return symptom;
    }
}
