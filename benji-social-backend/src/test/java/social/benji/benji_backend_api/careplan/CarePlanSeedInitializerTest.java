package social.benji.benji_backend_api.careplan;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;
import social.benji.benji_backend_api.careplan.domain.entity.CarePlan;
import social.benji.benji_backend_api.careplan.infrastructure.persistence.repository.CarePlanRepository;
import social.benji.benji_backend_api.careplan.infrastructure.seed.CarePlanSeedInitializer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CarePlanSeedInitializerTest {
    @Test
    void seedsSixTemplatesWhenRepositoryIsEmpty() {
        CarePlanRepository repository = mock(CarePlanRepository.class);
        when(repository.count()).thenReturn(0L);
        CarePlanSeedInitializer initializer = new CarePlanSeedInitializer(repository);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        ArgumentCaptor<CarePlan> captor = ArgumentCaptor.forClass(CarePlan.class);
        verify(repository, times(6)).save(captor.capture());
        List<CarePlan> plans = captor.getAllValues();
        assertThat(plans).extracting(CarePlan::getName)
                .containsExactlyInAnyOrder(
                        "Puppy Starter Plan", "Adult Dog Wellness", "Senior Dog Care",
                        "Kitten Starter Plan", "Adult Cat Wellness", "Senior Cat Care");
        assertThat(plans).allSatisfy(plan -> {
            assertThat(plan.isActive()).isTrue();
            assertThat(plan.getItems()).isNotEmpty();
        });
    }

    @Test
    void skipsSeedingWhenAnyTemplateAlreadyExists() {
        CarePlanRepository repository = mock(CarePlanRepository.class);
        when(repository.count()).thenReturn(3L);
        CarePlanSeedInitializer initializer = new CarePlanSeedInitializer(repository);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(repository, never()).save(any());
    }
}
