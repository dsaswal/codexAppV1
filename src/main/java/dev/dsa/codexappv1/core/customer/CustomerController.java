package dev.dsa.codexappv1.core.customer;

import dev.dsa.codexappv1.core.customer.dto.CustomerDto;
import dev.dsa.codexappv1.core.pagination.PageRequestFactory;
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
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/customers")
    public String customers(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size, Model model) {
        Page<Customer> customers = customerService.listCustomers(page, size);
        model.addAttribute("page", customers);
        model.addAttribute("customers", customers.getContent());
        model.addAttribute("pageSize", customers.getSize());
        return "customers/list";
    }

    @GetMapping("/customers/new")
    public String createForm(Model model) {
        model.addAttribute("customer", new CustomerDto());
        return "customers/form";
    }

    @PostMapping("/customers")
    public String create(@Valid @ModelAttribute("customer") CustomerDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request) {
        if (result.hasErrors()) {
            return "customers/form";
        }
        customerService.createCustomer(dto, request.getRemoteAddr());
        return "redirect:/customers";
    }

    @GetMapping("/customers/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Customer customer = customerService.findById(id).orElseThrow();
        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setFirstName(customer.getFirstName());
        dto.setLastName(customer.getLastName());
        dto.setEmail(customer.getEmail());
        dto.setStatus(customer.getStatus());
        model.addAttribute("customer", dto);
        return "customers/form";
    }

    @PostMapping("/customers/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("customer") CustomerDto dto, BindingResult result,
            javax.servlet.http.HttpServletRequest request) {
        if (result.hasErrors()) {
            return "customers/form";
        }
        customerService.updateCustomer(id, dto, request.getRemoteAddr());
        return "redirect:/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String delete(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        customerService.deleteCustomer(id, request.getRemoteAddr());
        return "redirect:/customers";
    }
}
