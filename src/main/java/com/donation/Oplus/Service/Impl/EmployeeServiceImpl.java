package com.donation.Oplus.Service.Impl;


import com.donation.Oplus.Exception.BadRequestException;
import com.donation.Oplus.Exception.DuplicateResourceException;
import com.donation.Oplus.Exception.ResourceNotFoundException;
import com.donation.Oplus.Exception.UnauthorizedActionException;
import com.donation.Oplus.Jwt.UserSecurity;
import com.donation.Oplus.Model.Dtos.EmployeeDtos;
import com.donation.Oplus.Model.Entity.Employee;
import com.donation.Oplus.Model.Entity.Institution;
import com.donation.Oplus.Model.Enums.InstitutionType;
import com.donation.Oplus.Model.Enums.Permission;
import com.donation.Oplus.Model.Enums.ROLE;
import com.donation.Oplus.Repository.EmployeeRepository;
import com.donation.Oplus.Repository.InstitutionRepository;
import com.donation.Oplus.Service.EmployeeService;
import com.donation.Oplus.common.CodeGeneratorService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final InstitutionRepository institutionRepository;
    private final PasswordEncoder passwordEncoder;


    @PreAuthorize("hasAnyAuthority('TIER_SYSTEM_ADMIN', " +
            "'TIER_GOVERNORATE_ADMIN', " +
            "'TIER_HOSPITAL_MANAGER')")
    @Transactional
    @Override
    public EmployeeDtos.EmployeeResponse createEmployee(EmployeeDtos.CreateEmployeeRequest request) {
        Employee actor = getCurrentAuthenticatedEmployee();
        validateCreateAccess(
                actor,
                request.role(),
                request.institutionCode(),
                request.permissions()
        );

        String requestedInstCode = normalizeLower(request.institutionCode());
        Institution actorInst = actor.getInstitution();
        Institution institution = (actorInst != null && actorInst.getInstitutionCode().equalsIgnoreCase(requestedInstCode))
                ? actorInst
                : institutionRepository.findByInstitutionCode(requestedInstCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Institution with this code does not exist: " + request.institutionCode()));

        if (!Boolean.TRUE.equals(institution.getIsActive())) {
            throw new BadRequestException("Cannot assign employees to an unapproved or inactive institution.");
        }

        if (!request.role().isAllowedIn(institution.getType())) {
            throw new BadRequestException(
                    "Role " + request.role() + " is not allowed in an institution of type " + institution.getType() + ".");
        }

        Set<Permission> allowedPermissions = request.role().resolveDefaultPermissions(institution.getType());
        Set<Permission> cleanRequestedPermissions = request.permissions() == null
                ? Set.of()
                : request.permissions().stream().filter(Objects::nonNull).collect(Collectors.toSet());

        if (!cleanRequestedPermissions.isEmpty() && !allowedPermissions.containsAll(cleanRequestedPermissions)) {
            throw new UnauthorizedActionException(
                    "Requested permissions exceed what role " + request.role() + " allows in this institution.");
        }

        Set<Permission> finalPermissions = cleanRequestedPermissions.isEmpty()
                ? new HashSet<>(allowedPermissions)
                : cleanRequestedPermissions;

        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedNationalId = request.nationalId().trim();
        String normalizedPhone = request.phone().trim();
        String fullName = request.firstName().trim() + " " + request.lastName().trim();

        checkCreateDuplicates(normalizedNationalId, normalizedEmail, normalizedPhone);

        Employee employee = Employee.builder()
                .fullName(fullName)
                .nationalId(normalizedNationalId)
                .email(normalizedEmail)
                .phone(normalizedPhone)
                .password(passwordEncoder.encode(request.password()))
                .employeeCode(codeGeneratorService.nextEmployeeCode())
                .institution(institution)
                .role(request.role())
                .permissions(finalPermissions)
                .build();

        Employee savedEmployee = employeeRepository.save(employee);

        return getEmployeeResponse(savedEmployee);
    }

    @PreAuthorize("hasAnyAuthority('TIER_SYSTEM_ADMIN', " +
            "'TIER_GOVERNORATE_ADMIN', " +
            "'TIER_HOSPITAL_MANAGER')")
    @Transactional
    @Override
    public EmployeeDtos.EmployeeResponse updateEmployee(EmployeeDtos.UpdateEmployeeRequest request,
                                                        String employeeId) {
        Employee actor = getCurrentAuthenticatedEmployee();
        Employee employee = employeeRepository.findByIdWithInstitution(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee with this ID does not exist: " + employeeId));

        validateUpdateAccess(
                actor,
                employee,
                request.role(),
                request.institutionCode(),
                request.permissions()
        );

        Institution finalInstitution = employee.getInstitution();
        boolean institutionChanged = false;
        String requestedInstCode = normalizeLower(request.institutionCode());

        if (!requestedInstCode.isEmpty()
                && (finalInstitution == null || !finalInstitution.getInstitutionCode().equalsIgnoreCase(requestedInstCode))) {
            finalInstitution = institutionRepository.findByInstitutionCode(requestedInstCode)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Institution with this code does not exist: " + request.institutionCode()));

            if (!Boolean.TRUE.equals(finalInstitution.getIsActive())) {
                throw new BadRequestException(
                        "Cannot assign employees to an unapproved or inactive institution.");
            }
            institutionChanged = true;
        }

        ROLE finalRole = request.role() != null ? request.role() : employee.getRole();

        if (finalRole.isRequiresInstitution() && finalInstitution == null) {
            throw new BadRequestException("Role " + finalRole + " must be assigned to an institution.");
        }

        if (finalInstitution != null && !finalRole.isAllowedIn(finalInstitution.getType())) {
            throw new BadRequestException(
                    "Role " + finalRole + " is not allowed in an institution of type "
                            + finalInstitution.getType() + ".");
        }

        InstitutionType instType = finalInstitution != null ? finalInstitution.getType() : null;
        Set<Permission> allowedPermissions = finalRole.resolveDefaultPermissions(instType);
        Set<Permission> cleanRequestedPermissions = request.permissions() == null
                ? Set.of()
                : request.permissions().stream().filter(Objects::nonNull).collect(Collectors.toSet());

        if (!cleanRequestedPermissions.isEmpty() && !allowedPermissions.containsAll(cleanRequestedPermissions)) {
            throw new UnauthorizedActionException(
                    "Requested permissions exceed what role " + finalRole + " allows in this institution.");
        }

        String newEmail = normalizeLower(request.email());
        boolean emailChanged = !newEmail.isEmpty() && !newEmail.equalsIgnoreCase(employee.getEmail());

        String newPhone = trim(request.phone());
        boolean phoneChanged = !newPhone.isEmpty() && !newPhone.equals(employee.getPhone());

        if (emailChanged || phoneChanged) {
            checkUpdateDuplicates(
                    employee.getEmployeeId(),
                    emailChanged ? newEmail : null,
                    phoneChanged ? newPhone : null
            );
            if (emailChanged) {
                employee.setEmail(newEmail);
            }
            if (phoneChanged) {
                employee.setPhone(newPhone);
            }
        }

        String newFullName = trim(request.fullName());
        if (!newFullName.isEmpty()) {
            employee.setFullName(newFullName);
        }

        if (request.isActive() != null) {
            employee.setIsActive(request.isActive());
        }

        boolean roleChanged = finalRole != employee.getRole();
        if (institutionChanged) {
            employee.setInstitution(finalInstitution);
        }
        if (roleChanged) {
            employee.setRole(finalRole);
        }

        if (employee.getPermissions() == null) {
            employee.setPermissions(new HashSet<>());
        }

        if (!cleanRequestedPermissions.isEmpty()) {
            employee.getPermissions().clear();
            employee.getPermissions().addAll(cleanRequestedPermissions);
        } else if (roleChanged || institutionChanged) {
            employee.getPermissions().clear();
            employee.getPermissions().addAll(allowedPermissions);
        }

        return getEmployeeResponse(employee);
    }

    @Override
    public List<EmployeeDtos.EmployeeResponse> getAllEmployees() {
        return List.of();
    }

    private void checkCreateDuplicates(String nationalId, String normalizedEmail, String phone) {
        List<String> conflicts = employeeRepository.findCreateConflicts(nationalId, normalizedEmail, phone);
        if (conflicts.contains("NATIONAL_ID")) {
            throw new DuplicateResourceException("Employee with this National ID already exists: " + nationalId);
        }
        if (conflicts.contains("EMAIL")) {
            throw new DuplicateResourceException("Employee with this Email already exists: " + normalizedEmail);
        }
        if (conflicts.contains("PHONE")) {
            throw new DuplicateResourceException("Employee with this Phone already exists: " + phone);
        }
    }

    private void checkUpdateDuplicates(String employeeId, String normalizedEmail, String phone) {
        if (normalizedEmail != null && phone != null) {
            List<String> conflicts = employeeRepository.findUpdateConflicts(employeeId, normalizedEmail, phone);
            if (conflicts.contains("EMAIL")) {
                throw new DuplicateResourceException("Employee with this Email already exists: " + normalizedEmail);
            }
            if (conflicts.contains("PHONE")) {
                throw new DuplicateResourceException("Employee with this Phone already exists: " + phone);
            }
            return;
        }
        if (normalizedEmail != null && employeeRepository.existsByEmailIgnoreCaseAndEmployeeIdNot(normalizedEmail, employeeId)) {
            throw new DuplicateResourceException("Employee with this Email already exists: " + normalizedEmail);
        }
        if (phone != null && employeeRepository.existsByPhoneAndEmployeeIdNot(phone, employeeId)) {
            throw new DuplicateResourceException("Employee with this Phone already exists: " + phone);
        }
    }

    private EmployeeDtos.@NonNull EmployeeResponse getEmployeeResponse(Employee emp) {
        String institutionId = emp.getInstitution() != null
                ? emp.getInstitution().getInstitutionId()
                : "Admin acc";
        return new EmployeeDtos.EmployeeResponse(
                emp.getEmployeeId(),
                emp.getEmployeeCode(),
                emp.getFullName(),
                emp.getEmail(),
                emp.getPhone(),
                emp.getNationalId(),
                institutionId,
                emp.getRole(),
                emp.getPermissions());
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeLower(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private Employee getCurrentAuthenticatedEmployee() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof UserSecurity(Employee currentUser))) {
            throw new UnauthorizedActionException("User is not authenticated.");
        }
        return currentUser;
    }

    private void validateCreateAccess(
            Employee actor,
            ROLE targetRole,
            String institutionCode,
            Set<Permission> requestedPermissions
    ) {
        if (targetRole == ROLE.SYSTEM_ADMIN || targetRole == ROLE.GOVERNORATE_ADMIN) {
            throw new UnauthorizedActionException("Admin accounts cannot be created through this endpoint.");
        }

        if (requestedPermissions != null
                && requestedPermissions.contains(Permission.CREATE_AND_MANAGE_SYSTEM_ACCOUNTS)) {
            throw new UnauthorizedActionException("Cannot assign system account management permission.");
        }

        switch (actor.getRole().getTier()) {
            case SYSTEM_ADMIN, GOVERNORATE_ADMIN -> {
            }
            case HOSPITAL_MANAGER -> {
                if (targetRole.getTier() != ROLE.AccountTier.STAFF) {
                    throw new UnauthorizedActionException("Hospital Manager can only create staff employees.");
                }
                if (actor.getInstitution() == null
                        || !actor.getInstitution().getInstitutionCode().equalsIgnoreCase(trim(institutionCode))) {
                    throw new UnauthorizedActionException("Hospital Manager can only add employees to their own institution.");
                }
            }
            default -> throw new UnauthorizedActionException("You are not authorized to create employees.");
        }
    }

    private void  validateUpdateAccess(
            Employee actor,
            Employee targetEmployee,
            ROLE requestedRole,
            String requestedInstitutionCode,
            Set<Permission> requestedPermissions
    ) {
        ROLE finalRole = requestedRole != null ? requestedRole : targetEmployee.getRole();

        if (targetEmployee.getRole() == ROLE.SYSTEM_ADMIN || targetEmployee.getRole() == ROLE.GOVERNORATE_ADMIN
                || finalRole == ROLE.SYSTEM_ADMIN || finalRole == ROLE.GOVERNORATE_ADMIN) {
            throw new UnauthorizedActionException("Admin accounts cannot be modified or assigned here.");
        }

        if (requestedPermissions != null
                && requestedPermissions.contains(Permission.CREATE_AND_MANAGE_SYSTEM_ACCOUNTS)) {
            throw new UnauthorizedActionException("Cannot assign system account management permission.");
        }

        switch (actor.getRole().getTier()) {
            case SYSTEM_ADMIN, GOVERNORATE_ADMIN -> {
            }
            case HOSPITAL_MANAGER -> {
                if (targetEmployee.getRole().getTier() != ROLE.AccountTier.STAFF
                        || finalRole.getTier() != ROLE.AccountTier.STAFF) {
                    throw new UnauthorizedActionException("Hospital Manager can only manage staff roles.");
                }

                Institution managerInst = actor.getInstitution();
                Institution currentEmpInst = targetEmployee.getInstitution();

                if (managerInst == null || currentEmpInst == null
                        || !managerInst.getInstitutionId().equals(currentEmpInst.getInstitutionId())) {
                    throw new UnauthorizedActionException("Hospital Manager can only update employees within their own institution.");
                }

                String trimmedRequestedCode = trim(requestedInstitutionCode);
                if (!trimmedRequestedCode.isEmpty()
                        && !managerInst.getInstitutionCode().equalsIgnoreCase(trimmedRequestedCode)) {
                    throw new UnauthorizedActionException("Hospital Manager cannot transfer employees to another institution.");
                }
            }
            default -> throw new UnauthorizedActionException("You are not authorized to update employees.");
        }
    }
}
