package dev.dsa.codexappv1.core.customer;

import dev.dsa.codexappv1.core.customer.dto.CustomerDto;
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
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerRestController {

    private final CustomerService customerService;

    @GetMapping
    public Page<Customer> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size) {
        return customerService.listCustomers(page, size);
    }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerDto dto,
            javax.servlet.http.HttpServletRequest request) {
        return ResponseEntity.ok(customerService.createCustomer(dto, request.getRemoteAddr()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> update(@PathVariable Long id, @Valid @RequestBody CustomerDto dto,
            javax.servlet.http.HttpServletRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, dto, request.getRemoteAddr()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, javax.servlet.http.HttpServletRequest request) {
        customerService.deleteCustomer(id, request.getRemoteAddr());
        return ResponseEntity.noContent().build();
    }
}
