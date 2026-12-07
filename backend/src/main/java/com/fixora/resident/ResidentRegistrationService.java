package com.fixora.resident;

import com.fixora.dto.ResidentRegistrationRequest;
import com.fixora.dto.ResidentRegistrationResponse;
import com.fixora.entity.Role;
import com.fixora.entity.User;
import com.fixora.property.Property;
import com.fixora.property.PropertyRepository;
import com.fixora.property.ManagerPropertyRepository;
import com.fixora.property.Unit;
import com.fixora.property.UnitRepository;
import com.fixora.repository.RoleRepository;
import com.fixora.repository.UserRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ResidentRegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PropertyRepository propertyRepository;
    private final ManagerPropertyRepository managerPropertyRepository;
    private final UnitRepository unitRepository;
    private final ResidentPropertyRepository residentPropertyRepository;
    private final PasswordEncoder passwordEncoder;

    public ResidentRegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PropertyRepository propertyRepository,
            ManagerPropertyRepository managerPropertyRepository,
            UnitRepository unitRepository,
            ResidentPropertyRepository residentPropertyRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.propertyRepository = propertyRepository;
        this.managerPropertyRepository = managerPropertyRepository;
        this.unitRepository = unitRepository;
        this.residentPropertyRepository = residentPropertyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ResidentRegistrationResponse registerResident(
            ResidentRegistrationRequest request) {

        // 1. Check duplicate username
        if (userRepository.existsByUsernameIgnoreCase(
                request.getUsername())) {

            throw new RuntimeException("Username already exists!");
        }

        // 2. Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException("Email already exists!");
        }

        // 3. Find Resident Role
        Role residentRole = roleRepository.findByRoleName("RESIDENT")
                .orElseThrow(() ->
                        new RuntimeException("RESIDENT role not found!"));

        // 4. Find Property
        Property property = propertyRepository.findById(
                request.getPropertyId())
                .orElseThrow(() ->
                        new RuntimeException("Property not found!"));

        // 5. Check whether property has a manager
        boolean hasManager =
                managerPropertyRepository.existsByPropertyId(
                        property.getId());

        if (!hasManager) {

            throw new RuntimeException(
                    "This property is not currently managed!");
        }

        // 6. Find Unit
        Unit unit = unitRepository.findById(
                request.getUnitId())
                .orElseThrow(() ->
                        new RuntimeException("Unit not found!"));

        // 7. Validate whether Unit belongs to selected Property
        Long actualPropertyId = unit.getFloor()
                .getBuilding()
                .getProperty()
                .getId();

        if (!actualPropertyId.equals(property.getId())) {

            throw new RuntimeException(
                    "Selected unit does not belong to this property!");
        }

        // 8. Check Unit Availability Status
        if (!"AVAILABLE".equals(unit.getAvailabilityStatus())) {

            throw new RuntimeException(
                    "This unit is currently unavailable!");
        }

        // 9. Check whether Unit is already reserved or occupied
        List<String> activeStatuses = List.of(
                "PENDING",
                "APPROVED"
        );

        boolean unitUnavailable =
                residentPropertyRepository
                        .existsByUnitIdAndApplicationStatusIn(
                                unit.getId(),
                                activeStatuses
                        );

        if (unitUnavailable) {

            throw new RuntimeException(
                    "This unit is already reserved or occupied!");
        }

        // 10. Create Resident Account
        User resident = new User();

        resident.setFirstName(request.getFirstName());
        resident.setLastName(request.getLastName());
        resident.setUsername(request.getUsername());
        resident.setEmail(request.getEmail());

        resident.setPassword(
                passwordEncoder.encode(request.getPassword()));

        resident.setPhone(request.getPhone());

        resident.setIsActive(false);
        resident.setAccountStatus("PENDING");

        Set<Role> roles = new HashSet<>();
        roles.add(residentRole);

        resident.setRoles(roles);

        User savedResident = userRepository.save(resident);

        // 11. Create Resident-Property Relationship
        ResidentProperty residentProperty =
                new ResidentProperty(
                        savedResident,
                        property,
                        unit
                );

        residentProperty.setApplicationStatus("PENDING");

        try {

            residentPropertyRepository.saveAndFlush(residentProperty);

        } catch (DataIntegrityViolationException exception) {

            throw new RuntimeException(
                    "This unit has just been reserved by another resident. "
                    + "Please select another unit!",
                    exception
            );
        }

        // 12. Return Registration Response
        return new ResidentRegistrationResponse(
                savedResident.getId(),
                savedResident.getFirstName(),
                savedResident.getLastName(),
                savedResident.getUsername(),
                savedResident.getEmail(),
                "RESIDENT",
                property.getId(),
                unit.getId(),
                "PENDING",
                "Resident registration submitted successfully. "
                + "Waiting for manager approval."
        );
    }
}