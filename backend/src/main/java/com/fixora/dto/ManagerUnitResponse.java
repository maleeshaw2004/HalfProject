package com.fixora.dto;

public record ManagerUnitResponse(
        Long unitId,
        Long propertyId,
        String propertyName,
        Long buildingId,
        String buildingName,
        Long floorId,
        String floorName,
        String unitNumber,
        String unitType,
        String availabilityStatus
) {
}