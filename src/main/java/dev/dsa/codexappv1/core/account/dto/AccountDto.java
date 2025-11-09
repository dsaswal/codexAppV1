package dev.dsa.codexappv1.core.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class AccountDto {
    private Long id;

    @NotBlank
    @Size(max = 50)
    private String accountNumber;

    @NotNull
    private Long customerId;

    @NotNull
    @DecimalMin(value = "0.0")
    private BigDecimal balance;

    @NotBlank
    private String type;
}
