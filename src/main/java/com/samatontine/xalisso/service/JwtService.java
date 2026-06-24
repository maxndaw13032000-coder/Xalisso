package com.samatontine.xalisso.service;

import static com.samatontine.xalisso.security.SecurityUtils.AUTHORITIES_CLAIM;
import static com.samatontine.xalisso.security.SecurityUtils.JWT_ALGORITHM;
import static com.samatontine.xalisso.security.SecurityUtils.USER_ID_CLAIM;

import com.samatontine.xalisso.security.DomainUserDetailsService.UserWithId;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Service for creating JWT tokens with professional claims.
 * Supports both regular and remember-me authentication.
 */
@Service
public class JwtService {

    private static final Logger LOG = LoggerFactory.getLogger(JwtService.class);

    private final JwtEncoder jwtEncoder;

    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds:0}")
    private long tokenValidityInSeconds;

    @Value("${jhipster.security.authentication.jwt.token-validity-in-seconds-for-remember-me:0}")
    private long tokenValidityInSecondsForRememberMe;

    @Value("${jhipster.security.authentication.jwt.issuer:Xalisso}")
    private String issuer;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    /**
     * Create JWT token from authentication.
     * Includes standard claims: iss, iat, nbf, exp, sub, jti, auth, userId
     */
    public String createToken(Authentication authentication, boolean rememberMe) {
        String authorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(" "));

        Instant now = Instant.now();
        Instant validity = now.plus(
            rememberMe ? this.tokenValidityInSecondsForRememberMe : this.tokenValidityInSeconds,
            ChronoUnit.SECONDS
        );

        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
            .issuedAt(now)
            .notBefore(now)
            .expiresAt(validity)
            .issuer(issuer)
            .subject(authentication.getName())
            .claim(AUTHORITIES_CLAIM, authorities);

        getUserId(authentication).ifPresent(userId -> builder.claim(USER_ID_CLAIM, userId));
        builder.id(UUID.randomUUID().toString());

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        String token = this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, builder.build())).getTokenValue();
        LOG.debug("Created JWT token for user: {}", authentication.getName());
        return token;
    }

    private Optional<Long> getUserId(Authentication authentication) {
        if (authentication.getPrincipal() instanceof UserWithId user) {
            return Optional.ofNullable(user.getId());
        }
        return Optional.empty();
    }
}
