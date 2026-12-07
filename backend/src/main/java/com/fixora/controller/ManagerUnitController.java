package com.fixora.controller;

import com.fixora.dto.ManagerUnitRequest;
import com.fixora.dto.ManagerUnitResponse;
import com.fixora.entity.User;
import com.fixora.property.ManagerUnitService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/units")
public class ManagerUnitController {

    private final ManagerUnitService managerUnitService;

    public ManagerUnitController(
            ManagerUnitService managerUnitService) {

        this.managerUnitService = managerUnitService;
    }


    // ==========================================
    // GET MANAGER UNITS
    // ==========================================

    @GetMapping
    public List<ManagerUnitResponse> getManagerUnits(
            Authentication authentication) {

        User manager = (User) authentication.getPrincipal();

        return managerUnitService.getManagerUnits(manager);
    }


    // ==========================================
    // ADD UNIT
    // ==========================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ManagerUnitResponse addUnit(
            Authentication authentication,
            @RequestBody ManagerUnitRequest request) {

        User manager = (User) authentication.getPrincipal();

        return managerUnitService.addUnit(manager, request);
    }


    // ==========================================
    // EDIT UNIT
    // ==========================================

    @PutMapping("/{unitId}")
    public ManagerUnitResponse updateUnit(
            @PathVariable Long unitId,
            Authentication authentication,
            @RequestBody ManagerUnitRequest request) {

        User manager = (User) authentication.getPrincipal();

        return managerUnitService.updateUnit(
                manager,
                unitId,
                request
        );
    }


    // ==========================================
    // DELETE UNIT
    // ==========================================

    @DeleteMapping("/{unitId}")
    public Map<String, String> deleteUnit(
            @PathVariable Long unitId,
            Authentication authentication) {

        User manager = (User) authentication.getPrincipal();

        String message = managerUnitService.deleteUnit(
                manager,
                unitId
        );

        return Map.of("message", message);
    }


    // ==========================================
    // HOLD UNIT
    // ==========================================

    @PatchMapping("/{unitId}/hold")
    public Map<String, String> holdUnit(
            @PathVariable Long unitId,
            Authentication authentication) {

        User manager = (User) authentication.getPrincipal();

        String message = managerUnitService.holdUnit(
                manager,
                unitId
        );

        return Map.of("message", message);
    }


    // ==========================================
    // RELEASE UNIT
    // ==========================================

    @PatchMapping("/{unitId}/release")
    public Map<String, String> releaseUnit(
            @PathVariable Long unitId,
            Authentication authentication) {

        User manager = (User) authentication.getPrincipal();

        String message = managerUnitService.releaseUnit(
                manager,
                unitId
        );

        return Map.of("message", message);
    }

}