package dev.dsa.codexappv1.core.profile;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class UserPreferences {

    @Column(name = "language", length = 10)
    private String language = "en";

    @Column(name = "timezone", length = 50)
    private String timezone = "UTC";

    @Column(name = "default_page_size")
    private Integer defaultPageSize = 10;

    @Column(name = "theme", length = 20)
    private String theme = "light";
}
