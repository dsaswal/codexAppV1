package dev.dsa.codexappv1.core.pagination;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.pagination")
public record PaginationProperties(int minSize, int maxSize, int defaultSize) {
}
