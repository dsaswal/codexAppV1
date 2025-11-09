package dev.dsa.codexappv1.core.pagination;

import dev.dsa.codexappv1.core.user.ApplicationUser;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PageRequestFactory {

    private final PaginationProperties paginationProperties;

    public Pageable create(int page, Integer requestedSize, ApplicationUser user) {
        int baseSize = Optional.ofNullable(user)
                .map(u -> Optional.ofNullable(u.getPreferences().getDefaultPageSize()).orElse(paginationProperties.defaultSize()))
                .orElse(paginationProperties.defaultSize());
        int size = Optional.ofNullable(requestedSize).orElse(baseSize);
        size = Math.max(paginationProperties.minSize(), Math.min(paginationProperties.maxSize(), size));
        return PageRequest.of(Math.max(page, 0), size);
    }
}
