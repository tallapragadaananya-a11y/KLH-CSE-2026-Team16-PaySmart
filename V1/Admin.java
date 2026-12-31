package com.paysmart.domain.model;

import com.paysmart.domain.contracts.AbstractAccount;
import com.paysmart.domain.enums.Enums.AdminRole;
import com.paysmart.domain.ids.Ids.AdminId;
import java.util.Objects;

public class Admin extends AbstractAccount {
    private final AdminId adminId;
    private final AdminRole role;

    public Admin(AdminId adminId, String name, String email, String passwordHash, AdminRole role) {
        super(name, email, passwordHash);
        this.adminId = Objects.requireNonNull(adminId);
        this.role = Objects.requireNonNull(role);
    }

    public AdminId getAdminId() { return adminId; }
    public AdminRole getRole() { return role; }
}