package dev.dsa.codexappv1.core.auditlog;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditRetentionService {

    private static final Logger log = LoggerFactory.getLogger(AuditRetentionService.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.audit.retention-days}")
    private int retentionDays;

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void purgeExpiredAuditLogs() {
        Instant threshold = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        int deleted = entityManager.createQuery("delete from AuditLog al where al.eventTime < :threshold")
                .setParameter("threshold", threshold)
                .executeUpdate();
        log.info("Purged {} audit logs older than {} days", deleted, retentionDays);
    }
}
