package com.petadoption.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("OWNER")
public class Owner extends User {

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pet> listedPets = new ArrayList<>();

    public Owner() {
        super();
        setRole(Role.OWNER);
    }

    public Owner(String name, String email, String password, String phone) {
        super(name, email, password, phone, Role.OWNER);
    }

    public List<Pet> getListedPets() {
        return listedPets;
    }

    public void setListedPets(List<Pet> listedPets) {
        this.listedPets = listedPets;
    }
}
