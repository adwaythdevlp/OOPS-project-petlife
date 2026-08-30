package com.petadoption.service;

import com.petadoption.model.Pet;
import com.petadoption.model.VaccinationRecord;
import com.petadoption.repository.VaccinationRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class VaccinationRecordService {

    private final VaccinationRecordRepository vaccinationRecordRepository;

    public VaccinationRecordService(VaccinationRecordRepository vaccinationRecordRepository) {
        this.vaccinationRecordRepository = vaccinationRecordRepository;
    }

    @Transactional
    public VaccinationRecord addRecord(Pet pet, String vaccineName, LocalDate dateGiven, LocalDate nextDueDate, String notes) {
        VaccinationRecord record = new VaccinationRecord(pet, vaccineName, dateGiven, nextDueDate, notes);
        return vaccinationRecordRepository.save(record);
    }

    public List<VaccinationRecord> getRecordsByPet(Pet pet) {
        return vaccinationRecordRepository.findByPet(pet);
    }
}
