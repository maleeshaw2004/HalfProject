package com.fixora.dto;

public record UnitOptionResponse(
        Long id,
        String unitNumber,
        String unitType,
        String buildingName,
        String floorName
) {
}