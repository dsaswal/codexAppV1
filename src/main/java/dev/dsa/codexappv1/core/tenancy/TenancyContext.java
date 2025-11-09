package dev.dsa.codexappv1.core.tenancy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenancyContext {
    private String tenantId;
    private String requestId;
}
