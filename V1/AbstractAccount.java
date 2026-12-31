package com.paysmart.domain.contracts;

import com.paysmart.domain.enums.Enums.AccountStatus;
import java.util.Objects;

public abstract class AbstractAccount {
    private String name;
    private final String email;
    private final String passwordHash;
    private AccountStatus status = AccountStatus.ACTIVE;

    protected AbstractAccount(String name, String email, String passwordHash) {
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public boolean isAllowedToLogin() {
        return this.status == AccountStatus.ACTIVE;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = Objects.requireNonNull(name); }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public AccountStatus getStatus() { return status; }
    protected void setStatus(AccountStatus status) { this.status = Objects.requireNonNull(status); }
}