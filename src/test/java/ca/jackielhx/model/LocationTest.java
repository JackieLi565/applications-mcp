package ca.jackielhx.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import ca.jackielhx.ApplicationException;

class LocationTest {

    @ParameterizedTest
    @ValueSource(strings = { "", "   " })
    void rejectsBlankName(String name) {
        assertThatThrownBy(() -> new Location(name)).isInstanceOf(ApplicationException.class);
    }

    @Test
    void acceptsName() {
        assertThat(new Location("Toronto").getName()).isEqualTo("Toronto");
    }
}
