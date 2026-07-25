package com.ikea.range.catalog.common.search;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SearchPropertiesTest {

    @Test
    void acceptsValidThreshold() {
        assertThat(new SearchProperties(0.75).threshold()).isEqualTo(0.75);
    }

    @Test
    void rejectsThresholdOutsideRange() {
        assertThatThrownBy(() -> new SearchProperties(0.0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new SearchProperties(1.5)).isInstanceOf(IllegalArgumentException.class);
    }
}
