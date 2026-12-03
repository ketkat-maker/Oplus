package com.donation.Oplus.Repository;

import com.donation.Oplus.Model.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNationalId(String nationalId);

    Employee findByInstitution_InstitutionId(String institutionId);

    Employee findByNationalIdIgnoreCase(String nationalId);
}
