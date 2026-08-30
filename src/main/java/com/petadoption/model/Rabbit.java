package com.petadoption.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Rabbit")
public class Rabbit extends Pet {

    private String cageSizeRequirement = "Large (Min 4x2 ft)";
    private String favoriteFood = "Fresh Hay & Greens";

    public Rabbit() {
        super();
    }

    public Rabbit(String name, String breed, Integer age, String gender, String vaccinationStatus,
                  String location, String description, String photoPath, Owner owner) {
        super(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
    }

    @Override
    public String displayPetInfo() {
        return String.format("Species: Rabbit | Breed: %s | Age: %d yrs | Cage Requirement: %s | Favorite Diet: %s",
                getBreed(), getAge(), cageSizeRequirement, favoriteFood);
    }

    public String getCageSizeRequirement() {
        return cageSizeRequirement;
    }

    public void setCageSizeRequirement(String cageSizeRequirement) {
        this.cageSizeRequirement = cageSizeRequirement;
    }

    public String getFavoriteFood() {
        return favoriteFood;
    }

    public void setFavoriteFood(String favoriteFood) {
        this.favoriteFood = favoriteFood;
    }
}
