package com.petadoption.repository;

import com.petadoption.model.ApprovalStatus;
import com.petadoption.model.Owner;
import com.petadoption.model.Pet;
import com.petadoption.model.PetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long> {

    List<Pet> findByStatusAndApprovalStatus(PetStatus status, ApprovalStatus approvalStatus);

    List<Pet> findByOwner(Owner owner);

    List<Pet> findByApprovalStatus(ApprovalStatus approvalStatus);

    @Query("SELECT p FROM Pet p WHERE p.status = :status AND p.approvalStatus = :approvalStatus " +
           "AND (:species IS NULL OR :species = '' OR TYPE(p) = :speciesType) " +
           "AND (:breed IS NULL OR :breed = '' OR LOWER(p.breed) LIKE LOWER(CONCAT('%', :breed, '%'))) " +
           "AND (:gender IS NULL OR :gender = '' OR p.gender = :gender) " +
           "AND (:location IS NULL OR :location = '' OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:minAge IS NULL OR p.age >= :minAge) " +
           "AND (:maxAge IS NULL OR p.age <= :maxAge)")
    List<Pet> filterPets(@Param("status") PetStatus status,
                         @Param("approvalStatus") ApprovalStatus approvalStatus,
                         @Param("species") String species,
                         @Param("speciesType") Class<?> speciesType,
                         @Param("breed") String breed,
                         @Param("gender") String gender,
                         @Param("location") String location,
                         @Param("minAge") Integer minAge,
                         @Param("maxAge") Integer maxAge);

    long countByStatus(PetStatus status);

    long countByApprovalStatus(ApprovalStatus approvalStatus);
}
