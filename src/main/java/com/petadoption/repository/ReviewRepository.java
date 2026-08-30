package com.petadoption.repository;

import com.petadoption.model.Adopter;
import com.petadoption.model.Pet;
import com.petadoption.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPet(Pet pet);

    List<Review> findByAdopter(Adopter adopter);

    Optional<Review> findByPetAndAdopter(Pet pet, Adopter adopter);

    boolean existsByPetAndAdopter(Pet pet, Adopter adopter);
}
