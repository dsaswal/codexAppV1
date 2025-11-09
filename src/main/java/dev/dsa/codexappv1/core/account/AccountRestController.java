package dev.dsa.codexappv1.core.account;

import dev.dsa.codexappv1.core.account.dto.AccountDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountRestController {

    private final AccountService accountService;

    @GetMapping
    public Page<Account> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size) {
        return accountService.listAccounts(page, size);
    }

    @PostMapping
    public ResponseEntity<Account> create(@Valid @RequestBody AccountDto dto,
            javax.servlet.http.HttpServletRequest request) {
        return ResponseEntity.ok(accountService.createAccount(dto, request.getRemoteAddr()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Account> update(@PathVariable Long id, @Valid @RequestBody AccountDto dto,
            javax.servlet.http.HttpServletRequest request) {
        return ResponseEntity.ok(accountService.updateAccount(id, dto, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        accountService.deleteAccount(id, request.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }
}
