package com.petadoption.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Cat")
public class Cat extends Pet {

    private boolean indoorOnly = true;
    private String temperament = "Playful & Affectionate";

    public Cat() {
        super();
    }

    public Cat(String name, String breed, Integer age, String gender, String vaccinationStatus,
               String location, String description, String photoPath, Owner owner) {
        super(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
    }

    @Override
    public String displayPetInfo() {
        return String.format("Species: Cat | Breed: %s | Age: %d yrs | Indoor Only: %s | Temperament: %s",
                getBreed(), getAge(), indoorOnly ? "Yes" : "No", temperament);
    }

    public boolean isIndoorOnly() {
        return indoorOnly;
    }

    public void setIndoorOnly(boolean indoorOnly) {
        this.indoorOnly = indoorOnly;
    }

    public String getTemperament() {
        return temperament;
    }

    public void setTemperament(String temperament) {
        this.temperament = temperament;
    }
}
