package com.petadoption.repository;

import com.petadoption.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdoptionRequestRepository extends JpaRepository<AdoptionRequest, Long> {

    List<AdoptionRequest> findByAdopter(Adopter adopter);

    List<AdoptionRequest> findByPet(Pet pet);

    List<AdoptionRequest> findByPetOwner(Owner owner);

    List<AdoptionRequest> findByPetAndStatus(Pet pet, RequestStatus status);

    Optional<AdoptionRequest> findByPetAndAdopter(Pet pet, Adopter adopter);

    boolean existsByPetAndAdopterAndStatusIn(Pet pet, Adopter adopter, List<RequestStatus> statuses);

    long countByStatus(RequestStatus status);
}
