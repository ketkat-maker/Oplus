package com.donation.Oplus.Model.Entity;

import com.donation.Oplus.Model.Enums.Permission;
import com.donation.Oplus.Model.Enums.ROLE;
import com.donation.Oplus.common.NanoId;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "employees", schema = "core_schema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {
    @Id
    @NanoId
    @Column(name = "employee_id", length = 12, updatable = false, nullable = false)
    private String employeeId;

    @Column(name = "employee_code", length = 20, unique = true, nullable = false, updatable = false)
    private String employeeCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_id")
    private Institution institution;

    @Column(name = "national_id", length = 14, unique = true, nullable = false)
    private String nationalId;

    @Column(name = "full_name", length = 150, nullable = false)
    private String fullName;

    @Column(name = "email", length = 150, unique = true, nullable = false)
    private String email;

    @Column(name = "phone", length = 20, unique = true, nullable = false)
    private String phone;

    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 30, nullable = false)
    private ROLE role;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Builder.Default
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "permissions", columnDefinition = "text[]", nullable = false)
    private Set<Permission> permissions = new HashSet<>();

    @PrePersist
    public void onCreated() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();

    }
}
