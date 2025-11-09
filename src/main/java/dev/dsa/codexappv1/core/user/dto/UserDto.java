package dev.dsa.codexappv1.core.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;

@Data
public class UserDto {
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String username;

    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @Email
    @NotBlank
    private String email;

    private boolean enabled = true;

    @NotNull
    private Integer defaultPageSize = 10;

    @NotBlank
    private String language = "en";

    @NotBlank
    private String timezone = "UTC";

    @NotBlank
    private String theme = "light";

    private Set<Long> roleIds = new HashSet<>();
    private Set<Long> roleProfileIds = new HashSet<>();
    private Set<Long> permissionIds = new HashSet<>();
}
