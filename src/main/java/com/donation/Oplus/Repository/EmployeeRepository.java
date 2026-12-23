package com.donation.Oplus.Repository;

import com.donation.Oplus.Model.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByNationalId(String nationalId);

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.institution WHERE LOWER(e.email) = LOWER(:email)")
    Optional<Employee> findByEmailWithInstitution(@Param("email") String email);

    @Query("SELECT e FROM Employee e LEFT JOIN FETCH e.institution WHERE e.employeeId = :employeeId")
    Optional<Employee> findByIdWithInstitution(@Param("employeeId") String employeeId);

    @Query("""
            SELECT CASE
                WHEN e.nationalId = :nationalId THEN 'NATIONAL_ID'
                WHEN LOWER(e.email) = :email THEN 'EMAIL'
        
                ELSE 'PHONE'
            END
            FROM Employee e
            WHERE e.nationalId = :nationalId
               OR LOWER(e.email) = :email
               OR e.phone = :phone
            """)
    List<String> findCreateConflicts(
            @Param("nationalId") String nationalId,
            @Param("email") String normalizedEmail,
            @Param("phone") String phone
    );

    boolean existsByEmailIgnoreCaseAndEmployeeIdNot(String email, String employeeId);

    boolean existsByPhoneAndEmployeeIdNot(String phone, String employeeId);

    @Query("""
            SELECT CASE
                WHEN LOWER(e.email) = :email THEN 'EMAIL'
                ELSE 'PHONE'
            END
            FROM Employee e
            WHERE e.employeeId <> :employeeId
              AND (LOWER(e.email) = :email OR e.phone = :phone)
            """)
    List<String> findUpdateConflicts(
            @Param("employeeId") String employeeId,
            @Param("email") String normalizedEmail,
            @Param("phone") String phone
    );

    List<Employee> findAllByInstitution_InstitutionId(String institutionId);

    Employee findByNationalIdIgnoreCase(String nationalId);
}
