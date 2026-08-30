package com.petadoption.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(String name, String email, String password, String phone) {
        super(name, email, password, phone, Role.ADMIN);
    }
}
