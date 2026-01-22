package org.example.dto;

import java.math.BigDecimal;
public record ProductFilterRequest(String nameContains,
                                   BigDecimal minPrice,
                                   BigDecimal maxPrice,
                                   Long categoryId) {}