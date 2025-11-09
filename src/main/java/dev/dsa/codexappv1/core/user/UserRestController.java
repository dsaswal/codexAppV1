package dev.dsa.codexappv1.core.user;

import dev.dsa.codexappv1.core.user.dto.UserDto;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestController {

    private final UserService userService;

    @GetMapping
    public Page<UserDto> list(@RequestParam(defaultValue = "0") int page) {
        return userService.listUsers(PageRequest.of(page, 10)).map(this::toDto);
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody UserDto dto,
            javax.servlet.http.HttpServletRequest request) {
        ApplicationUser user = userService.createUser(dto, request.getRemoteAddr());
        return ResponseEntity.ok(toDto(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable Long id, @Valid @RequestBody UserDto dto,
            javax.servlet.http.HttpServletRequest request) {
        ApplicationUser user = userService.updateUser(id, dto, request.getRemoteAddr());
        return ResponseEntity.ok(toDto(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        userService.deleteUser(id, request.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }

    private UserDto toDto(ApplicationUser user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.isEnabled());
        dto.setDefaultPageSize(user.getPreferences().getDefaultPageSize());
        dto.setLanguage(user.getPreferences().getLanguage());
        dto.setTimezone(user.getPreferences().getTimezone());
        dto.setTheme(user.getPreferences().getTheme());
        dto.getRoleIds().addAll(user.getRoles().stream().map(role -> role.getId()).toList());
        dto.getRoleProfileIds().addAll(user.getRoleProfiles().stream().map(profile -> profile.getId()).toList());
        dto.getPermissionIds().addAll(user.getDirectPermissions().stream().map(permission -> permission.getId()).toList());
        dto.setPassword(null);
        return dto;
    }
}
