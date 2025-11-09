package dev.dsa.codexappv1.core.role;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.permission.PermissionRepository;
import dev.dsa.codexappv1.core.role.dto.RoleDto;
import dev.dsa.codexappv1.core.role.dto.RoleProfileDto;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleProfileRepository roleProfileRepository;
    private final PermissionRepository permissionRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public Page<Role> listRoles(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<RoleProfile> listRoleProfiles(Pageable pageable) {
        return roleProfileRepository.findAll(pageable);
    }

    @Transactional
    public Role createRole(@Valid RoleDto dto, String ipAddress) {
        Role role = new Role();
        applyRoleDto(role, dto);
        Role saved = roleRepository.save(role);
        auditService.recordEvent(AuditLogAction.CREATE, "Role", String.valueOf(saved.getId()), null, saved, ipAddress);
        return saved;
    }

    @Transactional
    public Role updateRole(Long id, @Valid RoleDto dto, String ipAddress) {
        Role existing = roleRepository.findById(id).orElseThrow();
        Role before = cloneRole(existing);
        applyRoleDto(existing, dto);
        Role saved = roleRepository.save(existing);
        auditService.recordEvent(AuditLogAction.UPDATE, "Role", String.valueOf(saved.getId()), before, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public void deleteRole(Long id, String ipAddress) {
        roleRepository.findById(id).ifPresent(role -> {
            roleRepository.delete(role);
            auditService.recordEvent(AuditLogAction.DELETE, "Role", String.valueOf(id), role, null, ipAddress);
        });
    }

    @Transactional
    public RoleProfile createRoleProfile(@Valid RoleProfileDto dto, String ipAddress) {
        RoleProfile profile = new RoleProfile();
        applyProfileDto(profile, dto);
        RoleProfile saved = roleProfileRepository.save(profile);
        auditService.recordEvent(AuditLogAction.CREATE, "RoleProfile", String.valueOf(saved.getId()), null, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public RoleProfile updateRoleProfile(Long id, @Valid RoleProfileDto dto, String ipAddress) {
        RoleProfile existing = roleProfileRepository.findById(id).orElseThrow();
        RoleProfile before = cloneProfile(existing);
        applyProfileDto(existing, dto);
        RoleProfile saved = roleProfileRepository.save(existing);
        auditService.recordEvent(AuditLogAction.UPDATE, "RoleProfile", String.valueOf(saved.getId()), before, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public void deleteRoleProfile(Long id, String ipAddress) {
        roleProfileRepository.findById(id).ifPresent(profile -> {
            roleProfileRepository.delete(profile);
            auditService.recordEvent(AuditLogAction.DELETE, "RoleProfile", String.valueOf(id), profile, null,
                    ipAddress);
        });
    }

    @Transactional(readOnly = true)
    public Optional<Role> findRoleById(Long id) {
        return roleRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<RoleProfile> findProfileById(Long id) {
        return roleProfileRepository.findById(id);
    }

    private void applyRoleDto(Role role, RoleDto dto) {
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        role.setPermissions(dto.getPermissionIds().stream()
                .map(id -> permissionRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
        role.setInheritedRoles(dto.getInheritedRoleIds().stream()
                .map(id -> roleRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
    }

    private void applyProfileDto(RoleProfile profile, RoleProfileDto dto) {
        profile.setName(dto.getName());
        profile.setDescription(dto.getDescription());
        profile.setPermissions(dto.getPermissionIds().stream()
                .map(id -> permissionRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
        profile.setRoles(dto.getRoleIds().stream()
                .map(id -> roleRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
        profile.setChildProfiles(dto.getChildProfileIds().stream()
                .map(id -> roleProfileRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
    }

    private Role cloneRole(Role source) {
        Role clone = new Role();
        clone.setId(source.getId());
        clone.setName(source.getName());
        clone.setDescription(source.getDescription());
        return clone;
    }

    private RoleProfile cloneProfile(RoleProfile source) {
        RoleProfile clone = new RoleProfile();
        clone.setId(source.getId());
        clone.setName(source.getName());
        clone.setDescription(source.getDescription());
        return clone;
    }
}
