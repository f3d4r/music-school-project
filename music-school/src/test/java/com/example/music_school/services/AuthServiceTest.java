package com.example.music_school.services;

import com.example.music_school.dto.AuthResponse;
import com.example.music_school.dto.LoginRequest;
import com.example.music_school.entities.Role;
import com.example.music_school.entities.User;
import com.example.music_school.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService unit tests")
class AuthServiceTest {

    @Mock UserRepository           userRepository;
    @Mock PasswordEncoder          passwordEncoder;
    @Mock JwtService               jwtService;
    @Mock AuthenticationManager    authenticationManager;
    @Mock CustomUserDetailsService userDetailsService;

    @InjectMocks AuthService authService;

    private User buildUser(String email, Role role) {
        User u = new User();
        u.setId(1L); u.setEmail(email); u.setPassword("hashed");
        u.setFirstName("Ivan"); u.setLastName("Petrov");
        u.setRole(role); u.setEnabled(true);
        return u;
    }

    private LoginRequest lr(String email, String pw) {
        LoginRequest r = new LoginRequest(); r.setEmail(email); r.setPassword(pw); return r;
    }

    @Test
    @DisplayName("login: valid credentials -> returns AuthResponse with token")
    void login_validCredentials_returnsAuthResponse() {
        String email = "student@music.school";
        User user = buildUser(email, Role.STUDENT);
        UserDetails ud = org.springframework.security.core.userdetails.User
                .withUsername(email).password("hashed").roles("STUDENT").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername(email)).thenReturn(ud);
        when(jwtService.generateToken(ud)).thenReturn("mock-token");

        AuthResponse resp = authService.login(lr(email, "pass1234"));

        assertThat(resp.getToken()).isEqualTo("mock-token");
        assertThat(resp.getEmail()).isEqualTo(email);
        assertThat(resp.getRole()).isEqualTo("STUDENT");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("login: wrong credentials -> BadCredentialsException")
    void login_badCredentials_throwsException() {
        doThrow(new BadCredentialsException("Bad")).when(authenticationManager).authenticate(any());
        assertThatThrownBy(() -> authService.login(lr("x@x.com", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("login: disabled user -> DisabledException")
    void login_disabledUser_throwsDisabledException() {
        doThrow(new DisabledException("Disabled")).when(authenticationManager).authenticate(any());
        assertThatThrownBy(() -> authService.login(lr("b@x.com", "pass")))
                .isInstanceOf(DisabledException.class);
    }
}