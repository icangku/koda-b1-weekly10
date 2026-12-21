package koda.helpdesk.admin.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import koda.helpdesk.admin.dto.AddTeamMemberRequest;
import koda.helpdesk.admin.dto.AdminUserResponse;
import koda.helpdesk.admin.dto.SupportTeamRequest;
import koda.helpdesk.admin.dto.SupportTeamResponse;
import koda.helpdesk.exception.BusinessRuleException;
import koda.helpdesk.exception.ResourceNotFoundException;
import koda.helpdesk.team.entity.SupportTeam;
import koda.helpdesk.team.entity.SupportTeamMember;
import koda.helpdesk.team.repository.SupportTeamMemberRepository;
import koda.helpdesk.team.repository.SupportTeamRepository;
import koda.helpdesk.user.entity.Role;
import koda.helpdesk.user.entity.User;
import koda.helpdesk.user.entity.UserRole;
import koda.helpdesk.user.entity.UserRoleId;
import koda.helpdesk.user.repository.RoleRepository;
import koda.helpdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminManagementService {

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final SupportTeamRepository supportTeamRepository;
  private final SupportTeamMemberRepository teamMemberRepository;

  // --- User Management ---
  @Transactional(readOnly = true)
  public List<AdminUserResponse> getAllUsers() {
    return userRepository.findAll().stream()
        .map(AdminUserResponse::from)
        .toList();
  }

  @Transactional
  public AdminUserResponse assignRole(Long userId, String roleCode) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    Role role = roleRepository.findByCode(roleCode.trim().toUpperCase())
        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleCode));

    boolean alreadyAssigned = user.getUserRoles().stream()
        .anyMatch(ur -> ur.getRole().getId().equals(role.getId()));
    if (!alreadyAssigned) {
      UserRole userRole = UserRole.builder()
          .id(new UserRoleId(user.getId(), role.getId()))
          .user(user)
          .role(role)
          .build();
      user.getUserRoles().add(userRole);
      userRepository.saveAndFlush(user);
    }
    return AdminUserResponse.from(user);
  }

  @Transactional
  public AdminUserResponse setUserActive(Long userId, boolean active) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    user.setIsActive(active);
    return AdminUserResponse.from(userRepository.saveAndFlush(user));
  }

  // --- Support Team Management ---
  @Transactional(readOnly = true)
  public List<SupportTeamResponse> getAllTeams() {
    return supportTeamRepository.findAll().stream()
        .map(SupportTeamResponse::from)
        .toList();
  }

  @Transactional
  public SupportTeamResponse createTeam(SupportTeamRequest request) {
    String code = request.code().trim().toUpperCase();
    if (supportTeamRepository.existsByCode(code)) {
      throw new BusinessRuleException("DUPLICATE_TEAM_CODE", "Support team code already exists: " + code);
    }

    SupportTeam team = SupportTeam.builder()
        .code(code)
        .name(request.name().trim())
        .description(request.description())
        .isActive(true)
        .build();
    return SupportTeamResponse.from(supportTeamRepository.save(team));
  }

  @Transactional
  public SupportTeamResponse setTeamActive(Long teamId, boolean active) {
    SupportTeam team = supportTeamRepository.findById(teamId)
        .orElseThrow(() -> new ResourceNotFoundException("Support team not found with id: " + teamId));
    team.setIsActive(active);
    return SupportTeamResponse.from(supportTeamRepository.saveAndFlush(team));
  }

  @Transactional
  public void addTeamMember(Long teamId, AddTeamMemberRequest request) {
    SupportTeam team = supportTeamRepository.findById(teamId)
        .orElseThrow(() -> new ResourceNotFoundException("Support team not found with id: " + teamId));
    User user = userRepository.findById(request.userId())
        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));

    if (!Boolean.TRUE.equals(user.getIsActive())) {
      throw new BusinessRuleException("INACTIVE_USER", "Cannot add an inactive user to a support team");
    }

    SupportTeamMember existingMember = teamMemberRepository
        .findBySupportTeamIdAndUserId(teamId, user.getId())
        .orElse(null);

    if (existingMember != null) {
      if (Boolean.TRUE.equals(existingMember.getIsActive())) {
        throw new BusinessRuleException("DUPLICATE_MEMBER", "User is already an active member of this team");
      }
      existingMember.setIsActive(true);
      existingMember.setMemberRole(request.memberRole());
      teamMemberRepository.save(existingMember);
      return;
    }

    SupportTeamMember member = SupportTeamMember.builder()
        .supportTeam(team)
        .user(user)
        .memberRole(request.memberRole())
        .isActive(true)
        .build();
    teamMemberRepository.save(member);
  }
}