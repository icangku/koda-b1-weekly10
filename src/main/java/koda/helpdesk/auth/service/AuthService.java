package koda.helpdesk.auth.service;

import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import koda.helpdesk.auth.dto.AuthResponse;
import koda.helpdesk.auth.dto.CurrentUserResponse;
import koda.helpdesk.auth.dto.LoginRequest;
import koda.helpdesk.auth.dto.RegisterRequest;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.security.service.JwtService;
import koda.helpdesk.user.entity.Role;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.entity.UserRole;
import koda.helpdesk.user.entity.UserRoleId;
import koda.helpdesk.user.repository.RoleRepository;
import koda.helpdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  @Transactional
  public CurrentUserResponse register(RegisterRequest request) {
    String username = request.username().trim();
    String email = request.email().trim().toLowerCase();
    String employeeNumber = request.employeeNumber().trim();

    if (userRepository.existsByUsername(username)) {
      throw new BusinessRuleException("DUPLICATE_USERNAME", "Username already exists");
    }
    if (userRepository.existsByEmail(email)) {
      throw new BusinessRuleException("DUPLICATE_EMAIL", "Email already exists");
    }
    if (userRepository.existsByEmployeeNumber(employeeNumber)) {
      throw new BusinessRuleException("DUPLICATE_EMPLOYEE_NUMBER", "Employee number already exists");
    }

    Role requestRole = roleRepository.findByCode("REQUESTER")
        .orElseThrow(() -> new ResourceNotFoundException("Default role REQUESTER not found"));

    User user = User.builder()
        .username(username)
        .employeeNumber(employeeNumber)
        .fullName(request.fullName().trim())
        .email(email)
        .phone(request.phone() != null ? request.phone().trim() : null)
        .passwordHash(passwordEncoder.encode(request.password()))
        .isActive(true)
        .build();

    User saved = userRepository.save(user);

    UserRole userRole = UserRole.builder()
        .id(new UserRoleId(saved.getId(), requestRole.getId()))
        .user(saved)
        .role(requestRole)
        .build();

    saved.getUserRoles().add(userRole);
    return CurrentUserResponse.from(saved, List.of(requestRole.getCode()));
  }

  @Transactional(readOnly = true)
  public AuthResponse login(LoginRequest request) {
    String username = request.username().trim();
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(username, request.password()));

    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    List<String> roles = user.getUserRoles().stream()
        .map(ur -> ur.getRole().getCode())
        .toList();

    String token = jwtService.generateToken(user, roles);
    return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), CurrentUserResponse.from(user, roles));
  }

  @Transactional(readOnly = true)
  public CurrentUserResponse geCurrentUserResponse(String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    List<String> roles = user.getUserRoles().stream()
        .map(ur -> ur.getRole().getCode())
        .toList();

    return CurrentUserResponse.from(user, roles);
  }
}
