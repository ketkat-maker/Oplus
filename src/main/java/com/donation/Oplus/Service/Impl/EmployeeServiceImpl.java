package com.donation.Oplus.Service.Impl;


import com.donation.Oplus.Exption.DuplicateResourceException;
import com.donation.Oplus.Exption.ResourceNotFoundException;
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
import org.apache.coyote.BadRequestException;
import org.jspecify.annotations.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final InstitutionRepository institutionRepository;
    private final PasswordEncoder passwordEncoder;

    private  EmployeeDtos.@NonNull EmployeeResponse getEmployeeResponse(Employee emp) {
        return new EmployeeDtos.EmployeeResponse(
                emp.getEmployeeId(),
                emp.getEmployeeCode(),
                emp.getFullName(),
                emp.getEmail(),
                emp.getPhone(),
                emp.getNationalId(),
                emp.getInstitution().getInstitutionId(),
                emp.getRole(),
                emp.getPermissions());
    }

    @Transactional
    @Override
    public EmployeeDtos.EmployeeResponse createEmployee(EmployeeDtos.CreateEmployeeRequest request)
            throws BadRequestException {

        if (request.role() == ROLE.GOVERNORATE_ADMIN) {
            throw new BadRequestException("You are not authorized to create a Governorate Admin employee.");
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedNationalId = request.nationalId().trim();
        String fullName = request.firstName().trim() + " " + request.lastName().trim();

        if (employeeRepository.existsByNationalId(normalizedNationalId)) {
            throw new DuplicateResourceException("Employee with this National ID already exists: " + normalizedNationalId);
        }
        if (employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Employee with this Email already exists: " + normalizedEmail);
        }

        Institution institution = institutionRepository.findByInstitutionCode(request.institutionCode().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Institution with this code does not exist: " + request.institutionCode()));

        if (!Boolean.TRUE.equals(institution.getIsActive())) {
            throw new BadRequestException("Cannot assign employees to an unapproved or inactive institution.");
        }

        if (institution.getType() == InstitutionType.HOSPITAL_WITHOUT_BLOOD_BANK
                && !request.role().isAllowedInHospitalWithoutBloodBank()) {
            throw new BadRequestException("Role " + request.role() + " cannot work in a hospital without a blood bank.");
        }

        Set<Permission> finalPermissions = (request.permissions() == null || request.permissions().isEmpty())
                ? request.role().resolveDefaultPermissions(institution.getType())
                : new HashSet<>(request.permissions());

        if (institution.getType() == InstitutionType.HOSPITAL_WITHOUT_BLOOD_BANK
                && finalPermissions.stream().anyMatch(Permission::isBloodBankOnly)) {
            throw new BadRequestException("Hospital without a blood bank cannot assign blood-bank permissions (P-06 to P-11).");
        }

        // 7. بناء وحفظ الموظف
        Employee employee = Employee.builder()
                .fullName(fullName)
                .nationalId(normalizedNationalId)
                .email(normalizedEmail)
                .phone(request.phone().trim())
                .password(passwordEncoder.encode(request.password()))
                .employeeCode(codeGeneratorService.nextEmployeeCode())
                .institution(institution)
                .role(request.role())
                .permissions(finalPermissions)
                .build();


        Employee savedEmployee = employeeRepository.save(employee);

        return getEmployeeResponse(savedEmployee);
    }
    @Transactional
    @Override
    public EmployeeDtos.EmployeeResponse updateEmployee(EmployeeDtos.UpdateEmployeeRequest request, String employeeId) {
        return null;
    }
}
