package com.fixora.dto;

public record PropertyOptionResponse(
        Long id,
        String propertyName,
        String propertyType,
        String city
) {
}