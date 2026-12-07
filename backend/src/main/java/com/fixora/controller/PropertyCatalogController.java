package com.fixora.controller;

import com.fixora.dto.PropertyOptionResponse;
import com.fixora.dto.UnitOptionResponse;

import com.fixora.property.PropertyRepository;
import com.fixora.property.Unit;
import com.fixora.property.UnitRepository;
import com.fixora.resident.ResidentPropertyRepository;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/public/properties")
public class PropertyCatalogController {

    private final PropertyRepository propertyRepository;
    private final UnitRepository unitRepository;
    private final ResidentPropertyRepository residentPropertyRepository;

    public PropertyCatalogController(
            PropertyRepository propertyRepository,
            UnitRepository unitRepository,
            ResidentPropertyRepository residentPropertyRepository) {

        this.propertyRepository = propertyRepository;
        this.unitRepository = unitRepository;
        this.residentPropertyRepository = residentPropertyRepository;
    }

    // ==========================================
    // GET ALL PROPERTIES
    // ==========================================

    @GetMapping
    @Transactional(readOnly = true)
    public List<PropertyOptionResponse> getProperties() {

        return propertyRepository.findAll().stream()

                .map(property -> new PropertyOptionResponse(
                        property.getId(),
                        property.getPropertyName(),
                        property.getPropertyType(),
                        property.getCity()
                ))

                .toList();
    }

    // ==========================================
    // GET AVAILABLE UNITS OF A PROPERTY
    // ==========================================

    @GetMapping("/{propertyId}/units")
    @Transactional(readOnly = true)
    public List<UnitOptionResponse> getUnits(
            @PathVariable Long propertyId) {

        if (!propertyRepository.existsById(propertyId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Property not found"
            );
        }

        // Get only AVAILABLE units
        List<Unit> availableUnits =
                unitRepository
                        .findByFloor_Building_Property_IdAndAvailabilityStatus(
                                propertyId,
                                "AVAILABLE"
                        );

        // Exclude units with PENDING or APPROVED applications
        return availableUnits.stream()

                .filter(unit ->

                        !residentPropertyRepository
                                .existsByUnitIdAndApplicationStatusIn(
                                        unit.getId(),
                                        List.of("PENDING", "APPROVED")
                                )

                )

                .map(unit -> new UnitOptionResponse(
                        unit.getId(),
                        unit.getUnitNumber(),
                        unit.getUnitType(),
                        unit.getFloor().getBuilding().getBuildingName(),
                        unit.getFloor().getFloorName()
                ))

                .toList();
    }
}