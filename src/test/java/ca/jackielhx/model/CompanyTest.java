package ca.jackielhx.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ca.jackielhx.ApplicationException;

class CompanyTest {

    @ParameterizedTest
    @ValueSource(strings = { "", "   " })
    void rejectsBlankName(String name) {
        assertThatThrownBy(() -> new Company(name)).isInstanceOf(ApplicationException.class);
    }

    @Test
    void acceptsName() {
        assertThat(new Company("Acme").getName()).isEqualTo("Acme");
    }
}
