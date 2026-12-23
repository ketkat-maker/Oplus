package com.donation.Oplus.common;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CodeGeneratorService {
    private final JdbcTemplate jdbcTemplate;

    public String nextInstitutionCode() {
        return generateCode("core_schema.institution_code_seq", "ins");
    }

    public String nextEmployeeCode() {
        return generateCode("core_schema.employee_code_seq", "emp");
    }

    private String generateCode(String sequenceName, String prefix) {
        Long nextVal = jdbcTemplate.queryForObject(
                "SELECT nextval('" + sequenceName + "')",
                Long.class
        );
        if (nextVal == null) {
            throw new IllegalStateException("Failed to fetch next value from sequence: " + sequenceName);
        }
        return String.format("%s-%05d", prefix, nextVal);
    }


}
