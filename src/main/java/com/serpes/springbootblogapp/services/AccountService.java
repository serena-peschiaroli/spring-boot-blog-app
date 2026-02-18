package com.serpes.springbootblogapp.services;

import com.serpes.springbootblogapp.models.Account;
import com.serpes.springbootblogapp.models.Authority;
import com.serpes.springbootblogapp.repository.AccountRepository;
import com.serpes.springbootblogapp.repository.AuthorityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service

public class AccountService {

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private AuthorityRepository authorityRepository;

    //TODO: password hashing
    public Account save(Account account){
        account.setEmail(normalizeEmail(account.getEmail()));
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        return accountRepository.save(account);
    }

    public Optional<Account> findByEmail(String email){
        return accountRepository.findOneByEmailIgnoreCase(normalizeEmail(email));
    }

    public Account register(Account inputAccount) {
        String normalizedEmail = normalizeEmail(inputAccount.getEmail());
        if (findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("Email is already in use.");
        }

        Account account = new Account();
        account.setFirstName(inputAccount.getFirstName());
        account.setLastName(inputAccount.getLastName());
        account.setEmail(normalizedEmail);
        account.setPassword(passwordEncoder.encode(inputAccount.getPassword()));

        Authority userAuthority = authorityRepository.findById("ROLE_USER")
                .orElseGet(() -> {
                    Authority authority = new Authority();
                    authority.setName("ROLE_USER");
                    return authorityRepository.save(authority);
                });

        Set<Authority> authorities = new HashSet<>();
        authorities.add(userAuthority);
        account.setAuthorities(authorities);

        return accountRepository.save(account);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
