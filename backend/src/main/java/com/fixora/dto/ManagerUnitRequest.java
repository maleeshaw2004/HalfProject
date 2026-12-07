package com.fixora.dto;

public record ManagerUnitRequest(
        Long floorId,
        String unitNumber,
        String unitType
) {
}