package com.ikea.range.catalog.common.search;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

// Search tuning, bound from "catalog.search.*". Defaults to 0.6 when unset.
@ConfigurationProperties(prefix = "catalog.search")
public record SearchProperties(@DefaultValue("0.6") double threshold) {

    public SearchProperties {
        if (threshold <= 0.0 || threshold > 1.0) {
            throw new IllegalArgumentException("catalog.search.threshold must be in (0, 1]");
        }
    }
}
