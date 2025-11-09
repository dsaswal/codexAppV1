package dev.dsa.codexappv1.core.security;

import dev.dsa.codexappv1.core.user.ApplicationUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationUserDetailsService implements UserDetailsService {

    private final ApplicationUserRepository userRepository;
    private final PermissionResolver permissionResolver;

    @Override
    @Cacheable("users")
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findDetailedByUsername(username)
                .map(user -> new SecurityUser(user, permissionResolver.resolvePermissions(user)))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
