package dev.dsa.codexappv1.core.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;

@Data
public class RoleDto {
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String description;

    private Set<Long> permissionIds = new HashSet<>();
    private Set<Long> inheritedRoleIds = new HashSet<>();
}
