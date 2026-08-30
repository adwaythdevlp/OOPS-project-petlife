package com.petadoption.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Bird")
public class Bird extends Pet {

    private boolean canTalk = true;
    private String featherColor = "Vibrant Colors";

    public Bird() {
        super();
    }

    public Bird(String name, String breed, Integer age, String gender, String vaccinationStatus,
                String location, String description, String photoPath, Owner owner) {
        super(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
    }

    @Override
    public String displayPetInfo() {
        return String.format("Species: Bird | Breed: %s | Age: %d yrs | Vocal Ability: %s | Plumage: %s",
                getBreed(), getAge(), canTalk ? "Can Mimic Speech" : "Chirps Gently", featherColor);
    }

    public boolean isCanTalk() {
        return canTalk;
    }

    public void setCanTalk(boolean canTalk) {
        this.canTalk = canTalk;
    }

    public String getFeatherColor() {
        return featherColor;
    }

    public void setFeatherColor(String featherColor) {
        this.featherColor = featherColor;
    }
}
