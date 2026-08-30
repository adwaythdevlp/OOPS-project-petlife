package com.petadoption.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Dog")
public class Dog extends Pet {

    private String barkVolume = "Medium";
    private String exerciseNeeds = "High";

    public Dog() {
        super();
    }

    public Dog(String name, String breed, Integer age, String gender, String vaccinationStatus,
               String location, String description, String photoPath, Owner owner) {
        super(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
    }

    @Override
    public String displayPetInfo() {
        return String.format("Species: Dog | Breed: %s | Age: %d yrs | Bark Volume: %s | Exercise Needs: %s",
                getBreed(), getAge(), barkVolume, exerciseNeeds);
    }

    public String getBarkVolume() {
        return barkVolume;
    }

    public void setBarkVolume(String barkVolume) {
        this.barkVolume = barkVolume;
    }

    public String getExerciseNeeds() {
        return exerciseNeeds;
    }

    public void setExerciseNeeds(String exerciseNeeds) {
        this.exerciseNeeds = exerciseNeeds;
    }
}
