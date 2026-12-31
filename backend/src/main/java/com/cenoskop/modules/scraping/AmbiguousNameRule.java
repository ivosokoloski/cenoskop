package com.cenoskop.modules.scraping;

import com.cenoskop.shared.ProductNames;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Decides what to do when a price list contains the same product name more than once (ADR-0016). */
final class AmbiguousNameRule {

    private AmbiguousNameRule() {}

    /** Returns the products whose price is certain, in the order of the price list. */
    static List<PublishedPrice> keepCertain(List<PublishedPrice> prices) {
        LinkedHashSet<PublishedPrice> certain = new LinkedHashSet<>(prices);
        Map<String, Integer> nameCounts = certain.stream()
                .collect(Collectors.groupingBy(p -> ProductNames.normalize(p.name()), Collectors.summingInt(p -> 1)));
        return certain.stream()
                .filter(p -> nameCounts.get(ProductNames.normalize(p.name())) == 1)
                .toList();
    }
}
