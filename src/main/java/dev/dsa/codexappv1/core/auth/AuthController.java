package dev.dsa.codexappv1.core.auth;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.security.JwtService;
import dev.dsa.codexappv1.core.security.PermissionResolver;
import dev.dsa.codexappv1.core.user.ApplicationUser;
import dev.dsa.codexappv1.core.user.ApplicationUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import java.util.Set;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final ApplicationUserRepository userRepository;
    private final JwtService jwtService;
    private final PermissionResolver permissionResolver;
    private final AuditService auditService;

    @PostMapping("/token")
    public ResponseEntity<TokenResponse> authenticate(@RequestBody @Validated LoginRequest request,
            HttpServletRequest httpServletRequest) {
        String clientIp = StringUtils.hasText(request.getClientIp()) ? request.getClientIp()
                : httpServletRequest.getRemoteAddr();
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            ApplicationUser user = userRepository.findDetailedByUsername(request.getUsername()).orElseThrow();
            Set<String> permissions = permissionResolver.resolvePermissions(user);
            String token = jwtService.generateToken(user, Map.of("permissions", permissions));
            auditService.recordEvent(AuditLogAction.TOKEN_ISSUED, "USER", user.getUsername(), null, null, clientIp);
            TokenResponse response = new TokenResponse();
            response.setToken(token);
            response.setPermissions(permissions);
            response.setUsername(user.getUsername());
            return ResponseEntity.ok(response);
        } catch (AuthenticationException ex) {
            auditService.recordEvent(AuditLogAction.LOGIN_FAILURE, "USER", request.getUsername(), null,
                    ex.getMessage(), clientIp);
            throw ex;
        }
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
        private String clientIp;
    }

    @Data
    public static class TokenResponse {
        private String token;
        private Set<String> permissions;
        private String username;
    }
}
