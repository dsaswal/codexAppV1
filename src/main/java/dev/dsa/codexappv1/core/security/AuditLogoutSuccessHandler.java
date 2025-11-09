package dev.dsa.codexappv1.core.security;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.user.ApplicationUserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditLogoutSuccessHandler implements LogoutSuccessHandler {

    private final AuditService auditService;
    private final ApplicationUserRepository userRepository;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        String sessionId = session != null ? session.getId() : null;
        if (authentication != null) {
            auditService.recordEvent(AuditLogAction.LOGOUT, "USER", authentication.getName(), null, null,
                    request.getRemoteAddr());
            userRepository.findByUsername(authentication.getName()).ifPresent(user -> {
                if (sessionId != null) {
                    user.getActiveSessionIds().remove(sessionId);
                }
                userRepository.save(user);
            });
        }
        response.sendRedirect("/login?logout");
    }
}
