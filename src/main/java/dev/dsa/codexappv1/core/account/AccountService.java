package dev.dsa.codexappv1.core.account;

import dev.dsa.codexappv1.core.account.dto.AccountDto;
import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.customer.CustomerRepository;
import dev.dsa.codexappv1.core.pagination.PageRequestFactory;
import dev.dsa.codexappv1.core.security.SecurityUser;
import dev.dsa.codexappv1.core.user.ApplicationUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AuditService auditService;
    private final PageRequestFactory pageRequestFactory;

    @Transactional(readOnly = true)
    public Page<Account> listAccounts(int page, Integer size) {
        Pageable pageable = pageRequestFactory.create(page, size, resolveCurrentUser());
        return accountRepository.findAll(pageable);
    }

    @Transactional
    public Account createAccount(@Valid AccountDto dto, String ipAddress) {
        Account account = new Account();
        applyDto(account, dto);
        Account saved = accountRepository.save(account);
        auditService.recordEvent(AuditLogAction.CREATE, "Account", String.valueOf(saved.getId()), null, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public Account updateAccount(@NotNull Long id, @Valid AccountDto dto, String ipAddress) {
        Account existing = accountRepository.findById(id).orElseThrow();
        Account before = cloneAccount(existing);
        applyDto(existing, dto);
        Account saved = accountRepository.save(existing);
        auditService.recordEvent(AuditLogAction.UPDATE, "Account", String.valueOf(saved.getId()), before, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public void deleteAccount(@NotNull Long id, String ipAddress) {
        accountRepository.findById(id).ifPresent(account -> {
            accountRepository.delete(account);
            auditService.recordEvent(AuditLogAction.DELETE, "Account", String.valueOf(id), account, null,
                    ipAddress);
        });
    }

    @Transactional(readOnly = true)
    public Optional<Account> findById(Long id) {
        return accountRepository.findById(id);
    }

    private void applyDto(Account account, AccountDto dto) {
        account.setAccountNumber(dto.getAccountNumber());
        account.setCustomer(customerRepository.findById(dto.getCustomerId()).orElseThrow());
        account.setBalance(dto.getBalance());
        account.setType(dto.getType());
    }

    private Account cloneAccount(Account account) {
        Account clone = new Account();
        clone.setId(account.getId());
        clone.setAccountNumber(account.getAccountNumber());
        clone.setCustomer(account.getCustomer());
        clone.setBalance(account.getBalance());
        clone.setType(account.getType());
        return clone;
    }

    private ApplicationUser resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof SecurityUser securityUser) {
            return securityUser.getUser();
        }
        return null;
    }
}
