package ca.jackielhx.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ca.jackielhx.model.Location;

class LocationRepositoryTest {

    private LocationRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(LocationRepository.class);
        when(repository.findOrCreate(any())).thenCallRealMethod();
    }

    @Test
    void findOrCreateReturnsExistingLocation() {
        Location existing = new Location("Toronto");
        when(repository.findByName("Toronto")).thenReturn(Optional.of(existing));

        assertThat(repository.findOrCreate("Toronto")).isSameAs(existing);
        verify(repository, never()).save(any());
    }

    @Test
    void findOrCreateCreatesMissingLocation() {
        when(repository.findByName("Toronto")).thenReturn(Optional.empty());
        when(repository.save(any(Location.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Location created = repository.findOrCreate("Toronto");

        ArgumentCaptor<Location> captor = ArgumentCaptor.forClass(Location.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Toronto");
        assertThat(created).isSameAs(captor.getValue());
    }
}
