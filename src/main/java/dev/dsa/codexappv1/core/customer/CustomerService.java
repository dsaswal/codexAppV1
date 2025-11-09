package dev.dsa.codexappv1.core.customer;

import dev.dsa.codexappv1.core.auditlog.AuditLogAction;
import dev.dsa.codexappv1.core.auditlog.AuditService;
import dev.dsa.codexappv1.core.customer.dto.CustomerDto;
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
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AuditService auditService;
    private final PageRequestFactory pageRequestFactory;

    @Transactional(readOnly = true)
    public Page<Customer> listCustomers(int page, Integer size) {
        ApplicationUser user = resolveCurrentUser();
        Pageable pageable = pageRequestFactory.create(page, size, user);
        return customerRepository.findAll(pageable);
    }

    @Transactional
    public Customer createCustomer(@Valid CustomerDto dto, String ipAddress) {
        Customer customer = new Customer();
        applyDto(customer, dto);
        Customer saved = customerRepository.save(customer);
        auditService.recordEvent(AuditLogAction.CREATE, "Customer", String.valueOf(saved.getId()), null, saved, ipAddress);
        return saved;
    }

    @Transactional
    public Customer updateCustomer(@NotNull Long id, @Valid CustomerDto dto, String ipAddress) {
        Customer existing = customerRepository.findById(id).orElseThrow();
        Customer before = cloneCustomer(existing);
        applyDto(existing, dto);
        Customer saved = customerRepository.save(existing);
        auditService.recordEvent(AuditLogAction.UPDATE, "Customer", String.valueOf(saved.getId()), before, saved,
                ipAddress);
        return saved;
    }

    @Transactional
    public void deleteCustomer(@NotNull Long id, String ipAddress) {
        customerRepository.findById(id).ifPresent(customer -> {
            customerRepository.delete(customer);
            auditService.recordEvent(AuditLogAction.DELETE, "Customer", String.valueOf(id), customer, null,
                    ipAddress);
        });
    }

    @Transactional(readOnly = true)
    public Optional<Customer> findById(Long id) {
        return customerRepository.findById(id);
    }

    private void applyDto(Customer customer, CustomerDto dto) {
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setStatus(dto.getStatus());
    }

    private Customer cloneCustomer(Customer source) {
        Customer clone = new Customer();
        clone.setId(source.getId());
        clone.setFirstName(source.getFirstName());
        clone.setLastName(source.getLastName());
        clone.setEmail(source.getEmail());
        clone.setStatus(source.getStatus());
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
