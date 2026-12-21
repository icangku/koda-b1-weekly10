package koda.helpdesk.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import koda.helpdesk.auth.dto.AuthResponse;
import koda.helpdesk.auth.dto.LoginRequest;
import koda.helpdesk.security.service.JwtService;
import koda.helpdesk.user.entity.Role;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.entity.UserRole;
import koda.helpdesk.user.repository.RoleRepository;
import koda.helpdesk.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock
  private UserRepository userRepository;
  @Mock
  private RoleRepository roleRepository;
  @Mock
  private PasswordEncoder passwordEncoder;
  @Mock
  private AuthenticationManager authenticationManager;
  @Mock
  private JwtService jwtService;

  @InjectMocks
  private AuthService authService;

  @Test
  void login_shouldPassPasswordStringToAuthenticationManager() {
    Role requesterRole = Role.builder().id(1L).code("REQUESTER").name("Requester").build();
    User user = User.builder()
        .id(10L)
        .username("budi")
        .fullName("Budi")
        .email("budi@example.com")
        .employeeNumber("EMP-001")
        .isActive(true)
        .build();
    user.setUserRoles(Set.of(UserRole.builder().user(user).role(requesterRole).build()));

    when(userRepository.findByUsername("budi")).thenReturn(Optional.of(user));
    when(jwtService.generateToken(any(User.class), any())).thenReturn("jwt-token");
    when(jwtService.getExpirationSeconds()).thenReturn(3600L);

    AuthResponse response = authService.login(new LoginRequest(" budi ", "secret123"));

    ArgumentCaptor<UsernamePasswordAuthenticationToken> authCaptor = ArgumentCaptor
        .forClass(UsernamePasswordAuthenticationToken.class);
    verify(authenticationManager).authenticate(authCaptor.capture());

    assertThat(authCaptor.getValue().getPrincipal()).isEqualTo("budi");
    assertThat(authCaptor.getValue().getCredentials()).isEqualTo("secret123");
    assertThat(response.accessToken()).isEqualTo("jwt-token");
  }
}
