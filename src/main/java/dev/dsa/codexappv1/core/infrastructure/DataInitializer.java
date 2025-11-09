package dev.dsa.codexappv1.core.infrastructure;

import dev.dsa.codexappv1.core.account.Account;
import dev.dsa.codexappv1.core.account.AccountRepository;
import dev.dsa.codexappv1.core.customer.Customer;
import dev.dsa.codexappv1.core.customer.CustomerRepository;
import dev.dsa.codexappv1.core.permission.Permission;
import dev.dsa.codexappv1.core.permission.PermissionRepository;
import dev.dsa.codexappv1.core.role.Role;
import dev.dsa.codexappv1.core.role.RoleProfile;
import dev.dsa.codexappv1.core.role.RoleProfileRepository;
import dev.dsa.codexappv1.core.role.RoleRepository;
import dev.dsa.codexappv1.core.user.ApplicationUser;
import dev.dsa.codexappv1.core.user.ApplicationUserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final RoleProfileRepository roleProfileRepository;
    private final ApplicationUserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        Permission customerRead = createPermission("CUSTOMER_READ", "Read customers");
        Permission customerWrite = createPermission("CUSTOMER_WRITE", "Write customers");
        Permission customerAdmin = createPermission("CUSTOMER_ADMIN", "Manage customers");
        Permission accountRead = createPermission("ACCOUNT_READ", "Read accounts");
        Permission accountWrite = createPermission("ACCOUNT_WRITE", "Write accounts");
        Permission auditView = createPermission("AUDIT_VIEW", "View audit logs");

        Role customerManager = new Role();
        customerManager.setName("CUSTOMER_MANAGER");
        customerManager.setDescription("Customer manager role");
        customerManager.setPermissions(Set.of(customerRead, customerWrite));
        customerManager = roleRepository.save(customerManager);

        Role adminRole = new Role();
        adminRole.setName("ADMIN");
        adminRole.setDescription("Administrator role");
        adminRole.setPermissions(Set.of(customerRead, customerWrite, customerAdmin, accountRead, accountWrite, auditView));
        adminRole.getInheritedRoles().add(customerManager);
        adminRole = roleRepository.save(adminRole);

        RoleProfile supervisorProfile = new RoleProfile();
        supervisorProfile.setName("SUPERVISOR");
        supervisorProfile.setDescription("Supervisor profile");
        supervisorProfile.setRoles(Set.of(customerManager));
        supervisorProfile.setPermissions(Set.of(auditView));
        supervisorProfile = roleProfileRepository.save(supervisorProfile);

        ApplicationUser admin = new ApplicationUser();
        admin.setUsername("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("password"));
        admin.setRoles(Set.of(adminRole));
        admin.getPreferences().setDefaultPageSize(10);
        admin.getPreferences().setTheme("dark");
        admin.getPreferences().setLanguage("en");
        admin.getPreferences().setTimezone("UTC");
        userRepository.save(admin);

        ApplicationUser supervisor = new ApplicationUser();
        supervisor.setUsername("supervisor");
        supervisor.setEmail("supervisor@example.com");
        supervisor.setPassword(passwordEncoder.encode("password"));
        supervisor.setRoleProfiles(Set.of(supervisorProfile));
        supervisor.setRoles(Set.of(customerManager));
        supervisor.getPreferences().setDefaultPageSize(20);
        supervisor.getPreferences().setTheme("light");
        userRepository.save(supervisor);

        List<Customer> customers = List.of(createCustomer("Alice", "Anderson", "alice@example.com"),
                createCustomer("Bob", "Baker", "bob@example.com"));
        customerRepository.saveAll(customers);

        accountRepository.save(createAccount(customers.get(0), "ACC-100", BigDecimal.valueOf(1200), "CHECKING"));
        accountRepository.save(createAccount(customers.get(1), "ACC-200", BigDecimal.valueOf(8500), "SAVINGS"));

        log.info("Sample data initialized");
    }

    private Permission createPermission(String code, String description) {
        return permissionRepository.findByCode(code).orElseGet(() -> {
            Permission permission = new Permission();
            permission.setCode(code);
            permission.setDescription(description);
            return permissionRepository.save(permission);
        });
    }

    private Customer createCustomer(String firstName, String lastName, String email) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setStatus("ACTIVE");
        return customer;
    }

    private Account createAccount(Customer customer, String number, BigDecimal balance, String type) {
        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(number);
        account.setBalance(balance);
        account.setType(type);
        return account;
    }
}
