package dev.dsa.codexappv1.core.security;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.user.ApplicationUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final AuditService auditService;
    private final ApplicationUserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws ServletException, IOException {
        auditService.recordEvent(AuditLogAction.LOGIN_SUCCESS, "USER", authentication.getName(), null, null,
                request.getRemoteAddr());
        userRepository.findByUsername(authentication.getName()).ifPresent(user -> {
            user.getActiveSessionIds().add(request.getSession().getId());
            userRepository.save(user);
        });
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
