package dev.dsa.codexappv1.core.role;

import dev.dsa.codexappv1.core.permission.PermissionRepository;
import dev.dsa.codexappv1.core.role.dto.RoleDto;
import dev.dsa.codexappv1.core.role.dto.RoleProfileDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final RoleProfileRepository roleProfileRepository;

    @GetMapping("/roles")
    public String roles(Model model) {
        Page<Role> roles = roleService.listRoles(PageRequest.of(0, 20));
        model.addAttribute("roles", roles.getContent());
        model.addAttribute("profiles", roleService.listRoleProfiles(PageRequest.of(0, 20)).getContent());
        model.addAttribute("permissions", permissionRepository.findAll());
        model.addAttribute("roleForm", new RoleDto());
        model.addAttribute("profileForm", new RoleProfileDto());
        model.addAttribute("allRoles", roleRepository.findAll());
        model.addAttribute("allProfiles", roleProfileRepository.findAll());
        return "roles/list";
    }

    @PostMapping("/roles")
    public String createRole(@Valid @ModelAttribute("roleForm") RoleDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            return roles(model);
        }
        roleService.createRole(dto, request.getRemoteAddr());
        return "redirect:/roles";
    }

    @PostMapping("/roles/{id}")
    public String updateRole(@PathVariable Long id, @Valid @ModelAttribute("roleForm") RoleDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            return roles(model);
        }
        roleService.updateRole(id, dto, request.getRemoteAddr());
        return "redirect:/roles";
    }

    @PostMapping("/roles/{id}/delete")
    public String deleteRole(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        roleService.deleteRole(id, request.getRemoteAddr());
        return "redirect:/roles";
    }

    @PostMapping("/role-profiles")
    public String createProfile(@Valid @ModelAttribute("profileForm") RoleProfileDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            return roles(model);
        }
        roleService.createRoleProfile(dto, request.getRemoteAddr());
        return "redirect:/roles";
    }

    @PostMapping("/role-profiles/{id}")
    public String updateProfile(@PathVariable Long id, @Valid @ModelAttribute("profileForm") RoleProfileDto dto,
            BindingResult result, javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            return roles(model);
        }
        roleService.updateRoleProfile(id, dto, request.getRemoteAddr());
        return "redirect:/roles";
    }

    @PostMapping("/role-profiles/{id}/delete")
    public String deleteProfile(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        roleService.deleteRoleProfile(id, request.getRemoteAddr());
        return "redirect:/roles";
    }
}
