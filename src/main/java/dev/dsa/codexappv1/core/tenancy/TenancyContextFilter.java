package dev.dsa.codexappv1.core.tenancy;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class TenancyContextFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenancyContextFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String tenant = Optional.ofNullable(request.getHeader("X-Tenant-ID")).orElse("default");
        String requestId = Optional.ofNullable(request.getHeader("X-Request-ID")).orElse(UUID.randomUUID().toString());
        TenancyContext context = new TenancyContext(tenant, requestId);
        TenancyContextHolder.setContext(context);
        response.setHeader("X-Request-ID", requestId);
        log.debug("Tenancy context applied tenant={} requestId={}", tenant, requestId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenancyContextHolder.clear();
        }
    }
}
