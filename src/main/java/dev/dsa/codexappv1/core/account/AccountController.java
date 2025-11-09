package dev.dsa.codexappv1.core.account;

import dev.dsa.codexappv1.core.account.dto.AccountDto;
import dev.dsa.codexappv1.core.customer.CustomerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final CustomerRepository customerRepository;

    @GetMapping("/accounts")
    public String accounts(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) Integer size,
            Model model) {
        Page<Account> accountPage = accountService.listAccounts(page, size);
        model.addAttribute("page", accountPage);
        model.addAttribute("accounts", accountPage.getContent());
        model.addAttribute("customers", customerRepository.findAll());
        return "accounts/list";
    }

    @GetMapping("/accounts/new")
    public String createForm(Model model) {
        model.addAttribute("account", new AccountDto());
        model.addAttribute("customers", customerRepository.findAll());
        return "accounts/form";
    }

    @PostMapping("/accounts")
    public String create(@Valid @ModelAttribute("account") AccountDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("customers", customerRepository.findAll());
            return "accounts/form";
        }
        accountService.createAccount(dto, request.getRemoteAddr());
        return "redirect:/accounts";
    }

    @GetMapping("/accounts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Account account = accountService.findById(id).orElseThrow();
        AccountDto dto = new AccountDto();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setCustomerId(account.getCustomer().getId());
        dto.setBalance(account.getBalance());
        dto.setType(account.getType());
        model.addAttribute("account", dto);
        model.addAttribute("customers", customerRepository.findAll());
        return "accounts/form";
    }

    @PostMapping("/accounts/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("account") AccountDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("customers", customerRepository.findAll());
            return "accounts/form";
        }
        accountService.updateAccount(id, dto, request.getRemoteAddr());
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/{id}/delete")
    public String delete(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        accountService.deleteAccount(id, request.getRemoteAddr());
        return "redirect:/accounts";
    }
}
