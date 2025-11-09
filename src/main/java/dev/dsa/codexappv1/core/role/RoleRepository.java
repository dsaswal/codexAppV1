package dev.dsa.codexappv1.core.role;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    @EntityGraph(attributePaths = {"permissions", "inheritedRoles"})
    Optional<Role> findWithDetailsByName(String name);
}
