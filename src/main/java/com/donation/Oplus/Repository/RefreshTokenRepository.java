package com.donation.Oplus.Repository;

import com.donation.Oplus.Model.Entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    @Query("SELECT rt FROM RefreshToken rt JOIN FETCH rt.employee e LEFT JOIN FETCH e.institution WHERE rt.token = :token")
    Optional<RefreshToken> findByTokenWithEmployee(@Param("token") String token);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.employee.employeeId = :employeeId AND rt.revoked = false")
    void revokeAllByEmployeeId(@Param("employeeId") String employeeId);
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.revoked = true OR rt.expiresAt < :now")
    int deleteExpiredOrRevokedTokens(@Param("now") Instant now);
}