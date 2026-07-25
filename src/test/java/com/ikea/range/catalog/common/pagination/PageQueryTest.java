package com.ikea.range.catalog.common.pagination;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PageQueryTest {

    @Test
    void appliesDefaultsWhenParamsMissing() {
        PageQuery query = PageQuery.of(null, null);

        assertThat(query.page()).isZero();
        assertThat(query.size()).isEqualTo(20);
    }

    @Test
    void clampsSizeToMaximum() {
        PageQuery query = PageQuery.of(0, 5000);

        assertThat(query.size()).isEqualTo(100);
    }

    @Test
    void rejectsNegativeOrZeroValues() {
        PageQuery query = PageQuery.of(-3, 0);

        assertThat(query.page()).isZero();
        assertThat(query.size()).isEqualTo(20);
    }

    @Test
    void computesOffsetFromPageAndSize() {
        assertThat(PageQuery.of(3, 10).offset()).isEqualTo(30);
    }
}
