package dev.dsa.codexappv1.core.user;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.permission.PermissionRepository;
import dev.dsa.codexappv1.core.role.RoleProfileRepository;
import dev.dsa.codexappv1.core.role.RoleRepository;
import dev.dsa.codexappv1.core.user.dto.UserDto;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserService {

    private final ApplicationUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoleProfileRepository roleProfileRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public Page<ApplicationUser> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional
    public ApplicationUser createUser(@Valid UserDto dto, String ipAddress) {
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new IllegalArgumentException("Password is required for new users");
        }
        ApplicationUser user = new ApplicationUser();
        applyDto(user, dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        ApplicationUser saved = userRepository.save(user);
        auditService.recordEvent(AuditLogAction.CREATE, "User", String.valueOf(saved.getId()), null, saved, ipAddress);
        return saved;
    }

    @Transactional
    public ApplicationUser updateUser(Long id, @Valid UserDto dto, String ipAddress) {
        ApplicationUser existing = userRepository.findById(id).orElseThrow();
        ApplicationUser before = cloneUser(existing);
        applyDto(existing, dto);
        if (StringUtils.hasText(dto.getPassword())) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        ApplicationUser saved = userRepository.save(existing);
        auditService.recordEvent(AuditLogAction.UPDATE, "User", String.valueOf(saved.getId()), before, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public void deleteUser(Long id, String ipAddress) {
        userRepository.findById(id).ifPresent(user -> {
            userRepository.delete(user);
            auditService.recordEvent(AuditLogAction.DELETE, "User", String.valueOf(id), user, null, ipAddress);
        });
    }

    @Transactional(readOnly = true)
    public Optional<ApplicationUser> findById(Long id) {
        return userRepository.findById(id);
    }

    private void applyDto(ApplicationUser user, UserDto dto) {
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setEnabled(dto.isEnabled());
        user.getPreferences().setDefaultPageSize(dto.getDefaultPageSize());
        user.getPreferences().setLanguage(dto.getLanguage());
        user.getPreferences().setTimezone(dto.getTimezone());
        user.getPreferences().setTheme(dto.getTheme());
        Set<Long> roleIds = dto.getRoleIds();
        user.setRoles(roleIds.stream().map(id -> roleRepository.findById(id).orElseThrow()).collect(Collectors.toSet()));
        Set<Long> profileIds = dto.getRoleProfileIds();
        user.setRoleProfiles(profileIds.stream().map(id -> roleProfileRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
        Set<Long> permissionIds = dto.getPermissionIds();
        user.setDirectPermissions(permissionIds.stream()
                .map(id -> permissionRepository.findById(id).orElseThrow())
                .collect(Collectors.toSet()));
    }

    private ApplicationUser cloneUser(ApplicationUser source) {
        ApplicationUser clone = new ApplicationUser();
        clone.setId(source.getId());
        clone.setUsername(source.getUsername());
        clone.setEmail(source.getEmail());
        clone.setEnabled(source.isEnabled());
        clone.getPreferences().setDefaultPageSize(source.getPreferences().getDefaultPageSize());
        clone.getPreferences().setLanguage(source.getPreferences().getLanguage());
        clone.getPreferences().setTimezone(source.getPreferences().getTimezone());
        clone.getPreferences().setTheme(source.getPreferences().getTheme());
        return clone;
    }
}
