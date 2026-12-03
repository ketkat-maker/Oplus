package com.donation.Oplus.Service.Impl;


import com.donation.Oplus.Exption.DuplicateResourceException;
import com.donation.Oplus.Exption.ResourceNotFoundException;
import com.donation.Oplus.Model.Dtos.EmployeeDtos;
import com.donation.Oplus.Model.Entity.Employee;
import com.donation.Oplus.Model.Entity.Institution;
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


@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final CodeGeneratorService codeGeneratorService;
    private final InstitutionRepository institutionRepository;
    private final PasswordEncoder passwordEncoder;
    @Transactional
    @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    @Override
    public EmployeeDtos.EmployeeResponse createHospitalEmployee(EmployeeDtos.CreateEmployeeRequest request)
            throws BadRequestException {

        if (request.role() == ROLE.CENTRAL_ADMIN){
            throw new BadRequestException("You are not authorized to create a Central Admin employee.");
        }
        String normalizeEmail = request.email().trim().toLowerCase();
        boolean existsByNationalId = employeeRepository.existsByNationalId(request.nationalId());
        boolean existsByEmail = employeeRepository.existsByEmailIgnoreCase(normalizeEmail);
        if (existsByNationalId) {
            throw new DuplicateResourceException("Employee with this National ID already exists: " + request.nationalId());
        }
        if (existsByEmail) {
            throw new DuplicateResourceException("Employee with this Email already exists: " + normalizeEmail);
        }
        Institution institution = institutionRepository.findByInstitutionCode(request.institutionCode()).orElseThrow(
                ()-> new ResourceNotFoundException("Institution with this code does not exist: " + request.institutionCode())
        );

        Employee employee = Employee.builder()
                .fullName(request.firstName() + " " + request.lastName())
                .nationalId(request.nationalId())
                .email(normalizeEmail)
                .phone(request.phone())
                .password(passwordEncoder.encode(request.password()))
                .employeeCode(codeGeneratorService.nextEmployeeCode())
                .institution(institution)
                .role(request.role())
                .build();
        Employee emp = employeeRepository.save(employee);

        return getEmployeeResponse(emp);
    }


    private static EmployeeDtos.@NonNull EmployeeResponse getEmployeeResponse(Employee emp) {
        return new EmployeeDtos.EmployeeResponse(
                emp.getEmployeeId(),
                emp.getEmployeeCode(),
                emp.getFullName(),
                emp.getEmail(),
                emp.getPhone(),
                emp.getNationalId(),
                emp.getInstitution().getInstitutionId(),
                emp.getRole());
    }
}
