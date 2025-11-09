package dev.dsa.codexappv1.core.auditlog;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.dsa.codexappv1.core.tenancy.TenancyContext;
import dev.dsa.codexappv1.core.tenancy.TenancyContextHolder;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void recordEvent(AuditLogAction action, String entityName, String entityId, Object beforeState,
            Object afterState, String ipAddress) {
        AuditLog logEntry = new AuditLog();
        logEntry.setAction(action);
        logEntry.setEntityName(entityName);
        logEntry.setEntityId(entityId);
        logEntry.setBeforeState(toJson(beforeState));
        logEntry.setAfterState(toJson(afterState));
        logEntry.setIpAddress(ipAddress);
        logEntry.setEventTime(Instant.now());
        logEntry.setUsername(resolveUsername());
        TenancyContext context = TenancyContextHolder.getContext();
        logEntry.setRequestId(Optional.ofNullable(context.getRequestId()).orElse(UUID.randomUUID().toString()));
        logEntry.setTenantId(Optional.ofNullable(context.getTenantId()).orElse("default"));
        auditLogRepository.save(logEntry);
        Map<String, Object> exportPayload = Map.of(
                "action", action.name(),
                "entity", entityName,
                "entityId", entityId,
                "timestamp", logEntry.getEventTime().toString(),
                "tenantId", logEntry.getTenantId(),
                "requestId", logEntry.getRequestId(),
                "username", logEntry.getUsername());
        log.info("AUDIT_STREAM {}", toJson(exportPayload));
    }

    private String toJson(Object state) {
        if (state == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(state);
        } catch (JsonProcessingException e) {
            log.warn("Unable to serialize state for audit", e);
            return String.valueOf(state);
        }
    }

    private String resolveUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getName();
        }
        return "system";
    }
}
