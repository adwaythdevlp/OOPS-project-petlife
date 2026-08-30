package com.petadoption.repository;

import com.petadoption.model.Pet;
import com.petadoption.model.VaccinationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VaccinationRecordRepository extends JpaRepository<VaccinationRecord, Long> {
    List<VaccinationRecord> findByPet(Pet pet);
}
