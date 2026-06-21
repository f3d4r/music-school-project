package com.example.music_school.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtService unit tests")
class JwtServiceTest {

    private JwtService jwtService;

    private static final String SECRET = "super-secret-key-for-tests-must-be-256-bits-long-padXX";
    private static final long EXPIRATION_MS = 3_600_000L;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", EXPIRATION_MS);
    }

    private UserDetails ud(String email) {
        return User.withUsername(email).password("pw").roles("STUDENT").build();
    }

    @Test
    @DisplayName("generateToken: returns non-blank string")
    void generateToken_returnsNonBlank() {
        assertThat(jwtService.generateToken(ud("s@t.com"))).isNotBlank();
    }

    @Test
    @DisplayName("extractUsername: returns correct email")
    void extractUsername_returnsEmail() {
        String email = "t@m.school";
        String token = jwtService.generateToken(ud(email));
        assertThat(jwtService.extractUsername(token)).isEqualTo(email);
    }

    @Test
    @DisplayName("isTokenValid: valid token -> true")
    void isTokenValid_valid() {
        UserDetails u = ud("a@m.school");
        assertThat(jwtService.isTokenValid(jwtService.generateToken(u), u)).isTrue();
    }

    @Test
    @DisplayName("isTokenValid: different user -> false")
    void isTokenValid_differentUser() {
        UserDetails owner = ud("owner@m.school");
        UserDetails other = ud("other@m.school");
        assertThat(jwtService.isTokenValid(jwtService.generateToken(owner), other)).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: expired token -> false")
    void isTokenValid_expired() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", -1L);
        UserDetails u = ud("s@m.school");
        assertThat(jwtService.isTokenValid(jwtService.generateToken(u), u)).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: malformed token -> false")
    void isTokenValid_malformed() {
        assertThat(jwtService.isTokenValid("not.a.jwt", ud("x@x.com"))).isFalse();
    }

    @Test
    @DisplayName("isTokenValid: empty string -> false")
    void isTokenValid_empty() {
        assertThat(jwtService.isTokenValid("", ud("x@x.com"))).isFalse();
    }
}