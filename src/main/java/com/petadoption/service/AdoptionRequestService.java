package com.petadoption.service;

import com.petadoption.model.*;
import com.petadoption.notification.Notification;
import com.petadoption.repository.AdoptionRequestRepository;
import com.petadoption.repository.PetRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class AdoptionRequestService {

    private final AdoptionRequestRepository requestRepository;
    private final PetRepository petRepository;
    private final Notification emailNotification;
    private final Notification smsNotification;

    public AdoptionRequestService(AdoptionRequestRepository requestRepository,
                                  PetRepository petRepository,
                                  @Qualifier("emailNotification") Notification emailNotification,
                                  @Qualifier("smsNotification") Notification smsNotification) {
        this.requestRepository = requestRepository;
        this.petRepository = petRepository;
        this.emailNotification = emailNotification;
        this.smsNotification = smsNotification;
    }

    @Transactional
    public AdoptionRequest submitRequest(Pet pet, Adopter adopter, String message) {
        if (pet.getStatus() != PetStatus.AVAILABLE) {
            throw new IllegalStateException("Pet is not currently available for adoption.");
        }

        boolean existingPending = requestRepository.existsByPetAndAdopterAndStatusIn(
                pet, adopter, Arrays.asList(RequestStatus.PENDING, RequestStatus.APPROVED));
        if (existingPending) {
            throw new IllegalStateException("You already have an active adoption request for this pet.");
        }

        AdoptionRequest request = new AdoptionRequest(pet, adopter, message);
        AdoptionRequest savedRequest = requestRepository.save(request);

        // Notify Pet Owner using Email and SMS notification implementations (Polymorphism)
        String ownerMsg = String.format("New adoption request received from %s for your pet %s!", adopter.getName(), pet.getName());
        emailNotification.sendNotification(pet.getOwner(), ownerMsg);
        smsNotification.sendNotification(pet.getOwner(), ownerMsg);

        return savedRequest;
    }

    @Transactional
    public void approveRequest(Long requestId) {
        AdoptionRequest approvedRequest = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found: " + requestId));

        Pet pet = approvedRequest.getPet();

        // 1. Mark target request as APPROVED
        approvedRequest.setStatus(RequestStatus.APPROVED);
        requestRepository.save(approvedRequest);

        // 2. Mark Pet status as ADOPTED
        pet.setStatus(PetStatus.ADOPTED);
        petRepository.save(pet);

        // 3. Mark all other pending requests for this pet as REJECTED (auto-reject workflow requirement)
        List<AdoptionRequest> pendingRequests = requestRepository.findByPetAndStatus(pet, RequestStatus.PENDING);
        for (AdoptionRequest otherReq : pendingRequests) {
            if (!otherReq.getId().equals(requestId)) {
                otherReq.setStatus(RequestStatus.REJECTED);
                requestRepository.save(otherReq);

                String rejMsg = String.format("Your adoption request for %s was not selected as another adopter was approved.", pet.getName());
                emailNotification.sendNotification(otherReq.getAdopter(), rejMsg);
            }
        }

        // 4. Send Approval Notifications to approved adopter
        String appMsg = String.format("Congratulations! Your adoption request for %s has been APPROVED by the owner!", pet.getName());
        emailNotification.sendNotification(approvedRequest.getAdopter(), appMsg);
        smsNotification.sendNotification(approvedRequest.getAdopter(), appMsg);
    }

    @Transactional
    public void rejectRequest(Long requestId) {
        AdoptionRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found: " + requestId));

        request.setStatus(RequestStatus.REJECTED);
        requestRepository.save(request);

        String rejMsg = String.format("Update: Your adoption request for %s has been rejected.", request.getPet().getName());
        emailNotification.sendNotification(request.getAdopter(), rejMsg);
    }

    public List<AdoptionRequest> getRequestsByAdopter(Adopter adopter) {
        return requestRepository.findByAdopter(adopter);
    }

    public List<AdoptionRequest> getRequestsByOwner(Owner owner) {
        return requestRepository.findByPetOwner(owner);
    }

    public List<AdoptionRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public Optional<AdoptionRequest> findById(Long id) {
        return requestRepository.findById(id);
    }

    public long countPendingRequests() {
        return requestRepository.countByStatus(RequestStatus.PENDING);
    }

    public long countTotalRequests() {
        return requestRepository.count();
    }
}
