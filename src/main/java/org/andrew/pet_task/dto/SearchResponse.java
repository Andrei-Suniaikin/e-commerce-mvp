package org.andrew.pet_task.dto;

import org.andrew.pet_task.entity.Product;

import java.util.List;
import java.util.Map;

public record SearchResponse(
        List<Product> products,
        Map<String, Long> brandFacets,
        Map<String, Long> categoryFacets,
        Long totalElements
) {
}
