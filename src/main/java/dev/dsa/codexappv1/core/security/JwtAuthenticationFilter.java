package dev.dsa.codexappv1.core.security;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.user.ApplicationUserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final ApplicationUserRepository userRepository;
    private final PermissionResolver permissionResolver;
    private final AuditService auditService;

    public JwtAuthenticationFilter(JwtService jwtService, ApplicationUserRepository userRepository,
            PermissionResolver permissionResolver, AuditService auditService) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.permissionResolver = permissionResolver;
        this.auditService = auditService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Claims claims = jwtService.parseClaims(token);
                String username = claims.getSubject();
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    userRepository.findDetailedByUsername(username).ifPresent(user -> {
                        SecurityUser securityUser = new SecurityUser(user, permissionResolver.resolvePermissions(user));
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                securityUser, null, securityUser.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    });
                }
            } catch (Exception ex) {
                auditService.recordEvent(AuditLogAction.LOGIN_FAILURE, "JWT", null, null,
                        "Invalid token" + Optional.ofNullable(ex.getMessage()).orElse(""), request.getRemoteAddr());
            }
        }
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }
}
