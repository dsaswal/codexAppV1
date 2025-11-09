package dev.dsa.codexappv1.core.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationUserRepository extends JpaRepository<ApplicationUser, Long> {

    Optional<ApplicationUser> findByUsername(String username);

    @EntityGraph(attributePaths = {"roles", "roleProfiles", "roleProfiles.roles", "roleProfiles.childProfiles",
            "roleProfiles.permissions", "roles.permissions", "directPermissions"})
    Optional<ApplicationUser> findDetailedByUsername(String username);
}
