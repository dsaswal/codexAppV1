package dev.dsa.codexappv1.core.role;

import dev.dsa.codexappv1.core.permission.Permission;
import dev.dsa.codexappv1.core.role.dto.RoleDto;
import dev.dsa.codexappv1.core.role.dto.RoleProfileDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleRestController {

    private final RoleService roleService;

    @GetMapping
    public Page<RoleDto> listRoles(@RequestParam(defaultValue = "0") int page) {
        return roleService.listRoles(PageRequest.of(page, 10)).map(this::toRoleDto);
    }

    @PostMapping
    public ResponseEntity<RoleDto> createRole(@Valid @RequestBody RoleDto dto,
            javax.servlet.http.HttpServletRequest request) {
        Role role = roleService.createRole(dto, request.getRemoteAddr());
        return ResponseEntity.ok(toRoleDto(role));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoleDto> updateRole(@PathVariable Long id, @Valid @RequestBody RoleDto dto,
            javax.servlet.http.HttpServletRequest request) {
        Role role = roleService.updateRole(id, dto, request.getRemoteAddr());
        return ResponseEntity.ok(toRoleDto(role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        roleService.deleteRole(id, request.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profiles")
    public Page<RoleProfileDto> listProfiles(@RequestParam(defaultValue = "0") int page) {
        return roleService.listRoleProfiles(PageRequest.of(page, 10)).map(this::toProfileDto);
    }

    @PostMapping("/profiles")
    public ResponseEntity<RoleProfileDto> createProfile(@Valid @RequestBody RoleProfileDto dto,
            javax.servlet.http.HttpServletRequest request) {
        RoleProfile profile = roleService.createRoleProfile(dto, request.getRemoteAddr());
        return ResponseEntity.ok(toProfileDto(profile));
    }

    @PutMapping("/profiles/{id}")
    public ResponseEntity<RoleProfileDto> updateProfile(@PathVariable Long id, @Valid @RequestBody RoleProfileDto dto,
            javax.servlet.http.HttpServletRequest request) {
        RoleProfile profile = roleService.updateRoleProfile(id, dto, request.getRemoteAddr());
        return ResponseEntity.ok(toProfileDto(profile));
    }

    @DeleteMapping("/profiles/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        roleService.deleteRoleProfile(id, request.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }

    private RoleDto toRoleDto(Role role) {
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        dto.setDescription(role.getDescription());
        dto.getPermissionIds().addAll(role.getPermissions().stream().map(Permission::getId).toList());
        dto.getInheritedRoleIds().addAll(role.getInheritedRoles().stream().map(Role::getId).toList());
        return dto;
    }

    private RoleProfileDto toProfileDto(RoleProfile profile) {
        RoleProfileDto dto = new RoleProfileDto();
        dto.setId(profile.getId());
        dto.setName(profile.getName());
        dto.setDescription(profile.getDescription());
        dto.getPermissionIds().addAll(profile.getPermissions().stream().map(Permission::getId).toList());
        dto.getRoleIds().addAll(profile.getRoles().stream().map(Role::getId).toList());
        dto.getChildProfileIds().addAll(profile.getChildProfiles().stream().map(RoleProfile::getId).toList());
        return dto;
    }
}
