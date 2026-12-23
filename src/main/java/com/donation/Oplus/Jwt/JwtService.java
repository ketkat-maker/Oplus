package com.donation.Oplus.Jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final RsaKeyProperties rsaKeys;

    @Value("${application.security.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateAccessToken(UserSecurity userSecurity) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("employeeId", userSecurity.employee().getEmployeeId());
        claims.put("role", userSecurity.employee().getRole().name());
        claims.put("tier", userSecurity.employee().getRole().getTier().name());

        if (userSecurity.employee().getInstitution()!=null) {
            claims.put("institutionId", userSecurity.employee().getInstitution().getInstitutionId());
            claims.put("institutionType", userSecurity.employee().getInstitution().getType().name());
        }

        List<String> permissions = userSecurity.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).filter(Objects::nonNull)
                .filter(auth -> !auth.startsWith("ROLE_") && !auth.startsWith("TIER_"))
                .toList();
        claims.put("permissions", permissions);

        return Jwts.builder()
                .claims(claims)
                .subject(userSecurity.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(rsaKeys.getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()))
                && !isTokenExpired(token)
                && userDetails.isEnabled();
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(rsaKeys.getPublicKey()) // التحقق بالـ Public Key
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}