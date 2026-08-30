package com.petadoption.service;

import com.petadoption.model.*;
import com.petadoption.repository.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PetService {

    private final PetRepository petRepository;

    public PetService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    @Transactional
    public Pet createPetListing(String species, String name, String breed, Integer age, String gender,
                                String vaccinationStatus, String location, String description,
                                String photoPath, Owner owner) {
        Pet pet;
        switch (species.toUpperCase()) {
            case "DOG":
                pet = new Dog(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
                break;
            case "CAT":
                pet = new Cat(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
                break;
            case "RABBIT":
                pet = new Rabbit(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
                break;
            case "BIRD":
                pet = new Bird(name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
                break;
            default:
                throw new IllegalArgumentException("Unknown species: " + species);
        }

        pet.setStatus(PetStatus.AVAILABLE);
        pet.setApprovalStatus(ApprovalStatus.PENDING_APPROVAL); // Starts pending admin approval
        return petRepository.save(pet);
    }

    public List<Pet> getPublicAvailablePets() {
        return petRepository.findByStatusAndApprovalStatus(PetStatus.AVAILABLE, ApprovalStatus.APPROVED);
    }

    public List<Pet> filterPublicPets(String species, String breed, String gender, String location, Integer minAge, Integer maxAge) {
        Class<?> speciesType = null;
        if (species != null && !species.trim().isEmpty()) {
            switch (species.trim().toUpperCase()) {
                case "DOG": speciesType = Dog.class; break;
                case "CAT": speciesType = Cat.class; break;
                case "RABBIT": speciesType = Rabbit.class; break;
                case "BIRD": speciesType = Bird.class; break;
            }
        }
        return petRepository.filterPets(PetStatus.AVAILABLE, ApprovalStatus.APPROVED, species, speciesType, breed, gender, location, minAge, maxAge);
    }

    public List<Pet> getPetsByOwner(Owner owner) {
        return petRepository.findByOwner(owner);
    }

    public List<Pet> getPendingAdminApprovalPets() {
        return petRepository.findByApprovalStatus(ApprovalStatus.PENDING_APPROVAL);
    }

    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    public Optional<Pet> findById(Long id) {
        return petRepository.findById(id);
    }

    @Transactional
    public Pet approvePetListing(Long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found with ID: " + petId));
        pet.setApprovalStatus(ApprovalStatus.APPROVED);
        return petRepository.save(pet);
    }

    @Transactional
    public Pet rejectPetListing(Long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found with ID: " + petId));
        pet.setApprovalStatus(ApprovalStatus.REJECTED);
        return petRepository.save(pet);
    }

    @Transactional
    public void deletePet(Long petId) {
        petRepository.deleteById(petId);
    }

    public long countTotalPets() {
        return petRepository.count();
    }

    public long countAdoptedPets() {
        return petRepository.countByStatus(PetStatus.ADOPTED);
    }

    public long countPendingApprovalPets() {
        return petRepository.countByApprovalStatus(ApprovalStatus.PENDING_APPROVAL);
    }
}
