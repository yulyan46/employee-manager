package com.company.employeeprofile.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private final String jwtSecret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long jwtExpirationMs = 86400000L;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", jwtSecret);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", jwtExpirationMs);
        jwtTokenProvider.init();
    }

    @Test
    void generateToken_ShouldGenerateValidToken() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testuser");
        Collection<GrantedAuthority> authorities = Arrays.asList(
            new SimpleGrantedAuthority("ROLE_EMPLOYEE"),
            new SimpleGrantedAuthority("ROLE_MANAGER")
        );
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        String token = jwtTokenProvider.generateToken(authentication);

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    @Test
    void generateToken_ShouldIncludeUsernameInToken() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testuser");
        Collection<GrantedAuthority> authorities = Arrays.asList(
            new SimpleGrantedAuthority("ROLE_EMPLOYEE")
        );
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        String token = jwtTokenProvider.generateToken(authentication);
        String username = jwtTokenProvider.getUsernameFromToken(token);

        assertThat(username).isEqualTo("testuser");
    }

    @Test
    void generateToken_ShouldIncludeRolesInToken() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("testuser");
        Collection<GrantedAuthority> authorities = Arrays.asList(
            new SimpleGrantedAuthority("ROLE_EMPLOYEE"),
            new SimpleGrantedAuthority("ROLE_MANAGER")
        );
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        String token = jwtTokenProvider.generateToken(authentication);

        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        String roles = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("roles", String.class);

        assertThat(roles).contains("ROLE_EMPLOYEE");
        assertThat(roles).contains("ROLE_MANAGER");
    }

    @Test
    void generateTokenFromUsername_ShouldGenerateValidToken() {
        String username = "testuser";

        String token = jwtTokenProvider.generateTokenFromUsername(username);

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    @Test
    void generateTokenFromUsername_ShouldIncludeUsername() {
        String username = "testuser";

        String token = jwtTokenProvider.generateTokenFromUsername(username);
        String extractedUsername = jwtTokenProvider.getUsernameFromToken(token);

        assertThat(extractedUsername).isEqualTo(username);
    }

    @Test
    void getUsernameFromToken_ShouldExtractCorrectUsername() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("john.doe");
        Collection<GrantedAuthority> authorities = Arrays.asList(
            new SimpleGrantedAuthority("ROLE_EMPLOYEE")
        );
        when(authentication.getAuthorities()).thenReturn((Collection) authorities);

        String token = jwtTokenProvider.generateToken(authentication);
        String username = jwtTokenProvider.getUsernameFromToken(token);

        assertThat(username).isEqualTo("john.doe");
    }

    @Test
    void validateToken_ShouldReturnTrueForValidToken() {
        String token = jwtTokenProvider.generateTokenFromUsername("testuser");

        boolean isValid = jwtTokenProvider.validateToken(token);

        assertThat(isValid).isTrue();
    }

    @Test
    void validateToken_ShouldReturnFalseForInvalidToken() {
        String invalidToken = "invalid.jwt.token";

        boolean isValid = jwtTokenProvider.validateToken(invalidToken);

        assertThat(isValid).isFalse();
    }

    @Test
    void validateToken_ShouldReturnFalseForExpiredToken() {
        JwtTokenProvider tempProvider = new JwtTokenProvider();
        ReflectionTestUtils.setField(tempProvider, "jwtSecret", jwtSecret);
        ReflectionTestUtils.setField(tempProvider, "jwtExpirationMs", -1000L);
        tempProvider.init();

        String expiredToken = tempProvider.generateTokenFromUsername("testuser");

        boolean isValid = jwtTokenProvider.validateToken(expiredToken);

        assertThat(isValid).isFalse();
    }

    @Test
    void validateToken_ShouldReturnFalseForMalformedToken() {
        String malformedToken = "malformed.token.here";

        boolean isValid = jwtTokenProvider.validateToken(malformedToken);

        assertThat(isValid).isFalse();
    }

    @Test
    void validateToken_ShouldReturnFalseForEmptyToken() {
        String emptyToken = "";

        boolean isValid = jwtTokenProvider.validateToken(emptyToken);

        assertThat(isValid).isFalse();
    }

    @Test
    void generateToken_ShouldSetExpirationDate() {
        String token = jwtTokenProvider.generateTokenFromUsername("testuser");

        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        Date expiration = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();

        assertThat(expiration).isNotNull();
        assertThat(expiration).isAfter(new Date());
    }

    @Test
    void generateToken_ShouldSetIssuedAtDate() {
        String token = jwtTokenProvider.generateTokenFromUsername("testuser");

        SecretKey key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
        Date issuedAt = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getIssuedAt();

        assertThat(issuedAt).isNotNull();
        assertThat(issuedAt).isBeforeOrEqualTo(new Date());
    }
}
