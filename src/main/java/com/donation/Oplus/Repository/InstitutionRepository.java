package com.donation.Oplus.Repository;

import com.donation.Oplus.Model.Entity.Institution;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InstitutionRepository extends JpaRepository<Institution, String> {
    boolean existsByNameIgnoreCase(String name);

    Institution findByCityIgnoreCaseAndIsActiveTrue(String city);

    Optional<Institution> findByInstitutionCode(String s);

    boolean existsByNationalIdAndInstitution_InstitutionCode(@Pattern(regexp = "\\d{14}", message = "National ID must be 14 digits") String s, @NotNull(message = "Institution code is required") String s1);
}
