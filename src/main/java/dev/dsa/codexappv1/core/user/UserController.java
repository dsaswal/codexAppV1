package dev.dsa.codexappv1.core.user;

import dev.dsa.codexappv1.core.pagination.PageRequestFactory;
import dev.dsa.codexappv1.core.permission.Permission;
import dev.dsa.codexappv1.core.permission.PermissionRepository;
import dev.dsa.codexappv1.core.role.Role;
import dev.dsa.codexappv1.core.role.RoleProfile;
import dev.dsa.codexappv1.core.role.RoleProfileRepository;
import dev.dsa.codexappv1.core.role.RoleRepository;
import dev.dsa.codexappv1.core.security.SecurityUser;
import dev.dsa.codexappv1.core.user.dto.UserDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final RoleRepository roleRepository;
    private final RoleProfileRepository roleProfileRepository;
    private final PermissionRepository permissionRepository;
    private final PageRequestFactory pageRequestFactory;

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) Integer size,
            Model model) {
        ApplicationUser currentUser = resolveCurrentUser();
        Pageable pageable = pageRequestFactory.create(page, size, currentUser);
        Page<ApplicationUser> userPage = userService.listUsers(pageable);
        model.addAttribute("page", userPage);
        model.addAttribute("users", userPage.getContent());
        return "users/list";
    }

    @GetMapping("/users/new")
    public String createForm(Model model) {
        populateForm(model, new UserDto());
        return "users/form";
    }

    @PostMapping("/users")
    public String create(@Valid @ModelAttribute("user") UserDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            populateForm(model, dto);
            return "users/form";
        }
        userService.createUser(dto, request.getRemoteAddr());
        return "redirect:/users";
    }

    @GetMapping("/users/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ApplicationUser user = userService.findById(id).orElseThrow();
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.isEnabled());
        dto.setDefaultPageSize(user.getPreferences().getDefaultPageSize());
        dto.setLanguage(user.getPreferences().getLanguage());
        dto.setTimezone(user.getPreferences().getTimezone());
        dto.setTheme(user.getPreferences().getTheme());
        dto.getRoleIds().addAll(user.getRoles().stream().map(Role::getId).toList());
        dto.getRoleProfileIds().addAll(user.getRoleProfiles().stream().map(RoleProfile::getId).toList());
        dto.getPermissionIds().addAll(user.getDirectPermissions().stream().map(Permission::getId).toList());
        populateForm(model, dto);
        return "users/form";
    }

    @PostMapping("/users/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("user") UserDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            populateForm(model, dto);
            return "users/form";
        }
        userService.updateUser(id, dto, request.getRemoteAddr());
        return "redirect:/users";
    }

    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        userService.deleteUser(id, request.getRemoteAddr());
        return "redirect:/users";
    }

    private void populateForm(Model model, UserDto dto) {
        model.addAttribute("user", dto);
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("profiles", roleProfileRepository.findAll());
        model.addAttribute("permissions", permissionRepository.findAll());
    }

    private ApplicationUser resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof SecurityUser securityUser) {
            return securityUser.getUser();
        }
        return null;
    }
}
