package dev.dsa.codexappv1.core.auditlog;

import dev.dsa.codexappv1.core.pagination.PageRequestFactory;
import dev.dsa.codexappv1.core.security.SecurityUser;
import dev.dsa.codexappv1.core.tenancy.TenancyContextHolder;
import dev.dsa.codexappv1.core.user.ApplicationUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditRestController {

    private final AuditLogRepository auditLogRepository;
    private final PageRequestFactory pageRequestFactory;

    @GetMapping
    public ResponseEntity<Page<AuditLog>> auditLogs(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size) {
        ApplicationUser user = resolveCurrentUser();
        String tenant = TenancyContextHolder.getContext().getTenantId();
        Pageable pageable = pageRequestFactory.create(page, size, user);
        Page<AuditLog> auditPage = auditLogRepository.findByTenantId(tenant != null ? tenant : "default",
                PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("eventTime").descending()));
        return ResponseEntity.ok(auditPage);
    }

    private ApplicationUser resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof SecurityUser securityUser) {
            return securityUser.getUser();
        }
        return null;
    }
}
