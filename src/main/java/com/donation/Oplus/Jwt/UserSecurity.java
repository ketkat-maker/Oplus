package com.donation.Oplus.Jwt;

import com.donation.Oplus.Model.Entity.Employee;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record UserSecurity(Employee employee) implements UserDetails {
    @Override
    @NullMarked
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new java.util.ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + employee.getRole().name()));
        authorities.add(new SimpleGrantedAuthority("TIER_" + employee.getRole().getTier().name()));
        if (employee.getPermissions() != null) {
            employee.getPermissions().forEach(permission ->
                    authorities.add(new SimpleGrantedAuthority(permission.name()))
            );
        }
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return employee.getPassword();
    }

    @Override
    @NullMarked
    public String getUsername() {
        return employee.getEmail();
    }

    @Override
    public boolean isEnabled() {
        boolean activeEmp = Boolean.TRUE.equals(employee.getIsActive());
        boolean activeIns = employee.getInstitution() == null ||
                Boolean.TRUE.equals(employee.getInstitution().getIsActive());
        return activeEmp && activeIns;
    }


}
