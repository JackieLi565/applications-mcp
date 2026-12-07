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

import ca.jackielhx.model.Company;

class CompanyRepositoryTest {

    private CompanyRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(CompanyRepository.class);
        when(repository.findOrCreate(any())).thenCallRealMethod();
    }

    @Test
    void findOrCreateReturnsExistingCompany() {
        Company existing = new Company("Acme");
        when(repository.findByName("Acme")).thenReturn(Optional.of(existing));

        assertThat(repository.findOrCreate("Acme")).isSameAs(existing);
        verify(repository, never()).save(any());
    }

    @Test
    void findOrCreateCreatesMissingCompany() {
        when(repository.findByName("Acme")).thenReturn(Optional.empty());
        when(repository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Company created = repository.findOrCreate("Acme");

        ArgumentCaptor<Company> captor = ArgumentCaptor.forClass(Company.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Acme");
        assertThat(created).isSameAs(captor.getValue());
    }
}
