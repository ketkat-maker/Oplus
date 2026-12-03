package com.donation.Oplus.Model.Entity;

import com.donation.Oplus.Model.Enums.InstitutionType;
import com.donation.Oplus.common.NanoId;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "institutions", schema = "core_schema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Institution {
    @Id
    @NanoId
    @Column(name = "institution_id", length = 12, updatable = false, nullable = false)
    private String institutionId;
    @Column(name = "institution_code", length = 20, unique = true, updatable = false, nullable = false)
    private String institutionCode;

    @Column(name = "name", length = 150, unique = true, nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 30, nullable = false)
    private InstitutionType type;

    @Column(name = "city", length = 100, nullable = false)
    private String city;

    @Column(name = "address", columnDefinition = "TEXT", nullable = false)
    private String address;
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void onCreated() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();

    }
}
