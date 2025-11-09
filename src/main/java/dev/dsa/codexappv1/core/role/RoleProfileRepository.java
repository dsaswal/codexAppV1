package dev.dsa.codexappv1.core.role;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleProfileRepository extends JpaRepository<RoleProfile, Long> {

    Optional<RoleProfile> findByName(String name);

    @EntityGraph(attributePaths = {"permissions", "roles", "childProfiles"})
    Optional<RoleProfile> findWithDetailsByName(String name);
}
