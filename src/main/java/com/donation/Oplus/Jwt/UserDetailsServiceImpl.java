package com.donation.Oplus.Jwt;

import com.donation.Oplus.Model.Entity.Employee;
import com.donation.Oplus.Repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class UserDetailsServiceImpl implements UserDetailsService{
   private final EmployeeRepository employeeRepository;
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        String normalizedEmail = username.trim().toLowerCase();

        Employee employee = employeeRepository.findByEmailWithInstitution(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + normalizedEmail));

        return new UserSecurity(employee);
    }
}


