package com.digicart.admin.service;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.auth.model.UserAccount;
import com.digicart.auth.model.UserRole;
import com.digicart.auth.repository.UserAccountRepository;

@Component
@ConditionalOnProperty(name="digicart.admin-bootstrap.enabled",havingValue="true")
public class AdminBootstrapRunner implements ApplicationRunner {
    private static final Pattern STRONG_PASSWORD=Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,72}$",Pattern.DOTALL);
    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final String firstName,lastName,email,password;

    public AdminBootstrapRunner(UserAccountRepository users,PasswordEncoder passwords,
            @Value("${digicart.admin-bootstrap.first-name:}") String firstName,
            @Value("${digicart.admin-bootstrap.last-name:}") String lastName,
            @Value("${digicart.admin-bootstrap.email:}") String email,
            @Value("${digicart.admin-bootstrap.password:}") String password) {
        this.users=users; this.passwords=passwords; this.firstName=firstName.trim(); this.lastName=lastName.trim();
        this.email=email.trim().toLowerCase(Locale.ROOT); this.password=password;
    }

    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (users.countByRoleAndEnabledTrue(UserRole.ADMIN)>0) {
            System.out.println("DigiCart administrator bootstrap skipped because an enabled administrator already exists. Unset DIGICART_ADMIN_BOOTSTRAP_ENABLED and its credentials.");
            return;
        }
        if (firstName.isBlank()||lastName.isBlank()||email.isBlank()||!STRONG_PASSWORD.matcher(password).matches())
            throw new IllegalStateException("Admin bootstrap requires first/last name, email, and an 8-72 character password with upper/lowercase, number, and special character.");
        if (users.existsByEmailIgnoreCase(email))
            throw new IllegalStateException("The bootstrap email already belongs to a non-admin account; no changes were made.");
        users.saveAndFlush(new UserAccount(firstName,lastName,email,passwords.encode(password),null,UserRole.ADMIN));
        System.out.println("DigiCart administrator bootstrap completed. Unset DIGICART_ADMIN_BOOTSTRAP_ENABLED and its credentials, then restart.");
    }
}
