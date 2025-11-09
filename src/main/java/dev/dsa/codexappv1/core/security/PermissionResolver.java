package dev.dsa.codexappv1.core.security;

import dev.dsa.codexappv1.core.permission.Permission;
import dev.dsa.codexappv1.core.role.Role;
import dev.dsa.codexappv1.core.role.RoleProfile;
import dev.dsa.codexappv1.core.user.ApplicationUser;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PermissionResolver {

    public Set<String> resolvePermissions(ApplicationUser user) {
        Set<String> permissions = new HashSet<>();
        user.getDirectPermissions().forEach(p -> permissions.add(p.getCode()));
        user.getRoles().forEach(role -> collectRolePermissions(role, permissions));
        user.getRoleProfiles().forEach(profile -> collectProfilePermissions(profile, permissions, new HashSet<>()));
        return permissions;
    }

    private void collectRolePermissions(Role role, Set<String> permissions) {
        role.getPermissions().stream().map(Permission::getCode).forEach(permissions::add);
        role.getInheritedRoles().forEach(inherited -> collectRolePermissions(inherited, permissions));
    }

    private void collectProfilePermissions(RoleProfile profile, Set<String> permissions, Set<Long> visited) {
        if (profile.getId() != null && !visited.add(profile.getId())) {
            return;
        }
        profile.getPermissions().stream().map(Permission::getCode).forEach(permissions::add);
        profile.getRoles().forEach(role -> collectRolePermissions(role, permissions));
        profile.getChildProfiles().forEach(child -> collectProfilePermissions(child, permissions, visited));
    }
}
