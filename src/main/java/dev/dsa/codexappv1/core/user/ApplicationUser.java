package dev.dsa.codexappv1.core.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import dev.dsa.codexappv1.core.auditing.Auditable;
import dev.dsa.codexappv1.core.permission.Permission;
import dev.dsa.codexappv1.core.profile.UserPreferences;
import dev.dsa.codexappv1.core.role.Role;
import dev.dsa.codexappv1.core.role.RoleProfile;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class ApplicationUser extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 100)
    private String username;

    @JsonIgnore
    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "enabled")
    private boolean enabled = true;

    @Embedded
    private UserPreferences preferences = new UserPreferences();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_role_profiles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_profile_id"))
    private Set<RoleProfile> roleProfiles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_permissions",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> directPermissions = new HashSet<>();

    @JsonIgnore
    @ElementCollection
    @JoinTable(name = "user_active_sessions", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "session_id")
    private Set<String> activeSessionIds = new HashSet<>();
}
