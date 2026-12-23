package com.donation.Oplus.Service.Impl;

import com.donation.Oplus.Model.Dtos.AuthDtos;
import com.donation.Oplus.Exception.BadRequestException;
import com.donation.Oplus.Jwt.JwtService;
import com.donation.Oplus.Jwt.UserSecurity;
import com.donation.Oplus.Model.Entity.Employee;
import com.donation.Oplus.Model.Entity.RefreshToken;
import com.donation.Oplus.Repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${application.security.jwt.refresh-token-expiration}")
    private long refreshExpirationMs;

    @Transactional
    public String createRefreshToken(Employee employee) {
        refreshTokenRepository.revokeAllByEmployeeId(employee.getEmployeeId());

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID() + "-" + UUID.randomUUID())
                .employee(employee)
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    @Transactional
    public AuthDtos.AuthResponse refreshAccessToken(String requestRefreshToken) {
        RefreshToken storedToken = refreshTokenRepository.findByTokenWithEmployee(requestRefreshToken)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token."));

        if (storedToken.isRevoked() || storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Refresh token is expired or revoked. Please login again.");
        }

        Employee employee = storedToken.getEmployee();
        UserSecurity userSecurity = new UserSecurity(employee);

        if (!userSecurity.isEnabled()) {
            storedToken.setRevoked(true);
            throw new BadRequestException("Account or institution has been deactivated.");
        }

        storedToken.setRevoked(true);
        String newAccessToken = jwtService.generateAccessToken(userSecurity);
        String newRefreshToken = createRefreshToken(employee);

        return new AuthDtos.AuthResponse(
                newAccessToken,
                newRefreshToken,
                mapToProfile(employee)
        );
    }

    public AuthDtos.EmployeeProfile mapToProfile(Employee employee) {
        return AuthDtos.EmployeeProfile.builder()
                .employeeId(employee.getEmployeeId())
                .email(employee.getEmail())
                .role(employee.getRole())
                .tier(employee.getRole().getTier())
                .institutionId(employee.getInstitution() != null ? employee.getInstitution().getInstitutionId() : null)
                .institutionType(employee.getInstitution() != null ? employee.getInstitution().getType() : null)
                .permissions(employee.getPermissions())
                .build();
    }
    @Scheduled(cron = "0 0 3 * * *", zone = "Africa/Cairo") // بتشتغل كل يوم الساعة 3 الفجر بتوقيت القاهرة
    @Transactional
    public void purgeExpiredAndRevokedTokens() {
        int deletedCount = refreshTokenRepository.deleteExpiredOrRevokedTokens(Instant.now());
        if (deletedCount > 0) {
            System.out.println("Purged " + deletedCount + " expired or revoked refresh tokens.");}
    }
}