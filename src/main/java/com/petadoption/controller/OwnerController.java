package com.petadoption.controller;

import com.petadoption.model.*;
import com.petadoption.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/owner")
public class OwnerController {

    private final UserService userService;
    private final PetService petService;
    private final AdoptionRequestService requestService;
    private final VaccinationRecordService vaccinationService;
    private final FileStorageService fileStorageService;

    public OwnerController(UserService userService, PetService petService,
                           AdoptionRequestService requestService,
                           VaccinationRecordService vaccinationService,
                           FileStorageService fileStorageService) {
        this.userService = userService;
        this.petService = petService;
        this.requestService = requestService;
        this.vaccinationService = vaccinationService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Owner owner = (Owner) userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found"));

        List<Pet> pets = petService.getPetsByOwner(owner);
        List<AdoptionRequest> requests = requestService.getRequestsByOwner(owner);

        model.addAttribute("owner", owner);
        model.addAttribute("pets", pets);
        model.addAttribute("requests", requests);

        return "owner/dashboard";
    }

    @GetMapping("/pets/new")
    public String addPetForm(Model model) {
        return "owner/add-pet";
    }

    @PostMapping("/pets/new")
    public String savePet(@RequestParam("species") String species,
                          @RequestParam("name") String name,
                          @RequestParam("breed") String breed,
                          @RequestParam("age") Integer age,
                          @RequestParam("gender") String gender,
                          @RequestParam("vaccinationStatus") String vaccinationStatus,
                          @RequestParam("location") String location,
                          @RequestParam("description") String description,
                          @RequestParam(value = "photo", required = false) MultipartFile photo,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {

        Owner owner = (Owner) userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found"));

        String photoPath = fileStorageService.storeFile(photo);
        if (photoPath == null) {
            // Default fallback image depending on species
            photoPath = "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500&auto=format&fit=crop&q=60";
        }

        try {
            Pet pet = petService.createPetListing(species, name, breed, age, gender, vaccinationStatus, location, description, photoPath, owner);
            redirectAttributes.addFlashAttribute("successMessage", "Pet listing submitted successfully! Pending admin approval.");
            return "redirect:/owner/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/owner/pets/new";
        }
    }

    @GetMapping("/pets")
    public String myPets(Authentication authentication, Model model) {
        Owner owner = (Owner) userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found"));

        model.addAttribute("pets", petService.getPetsByOwner(owner));
        return "owner/my-pets";
    }

    @PostMapping("/pets/{id}/delete")
    public String deletePet(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            petService.deletePet(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pet listing deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/owner/pets";
    }

    @GetMapping("/requests")
    public String viewRequests(Authentication authentication, Model model) {
        Owner owner = (Owner) userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found"));

        model.addAttribute("requests", requestService.getRequestsByOwner(owner));
        return "owner/requests";
    }

    @PostMapping("/requests/{id}/approve")
    public String approveRequest(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            requestService.approveRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Adoption request APPROVED! Pet status set to ADOPTED.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/owner/requests";
    }

    @PostMapping("/requests/{id}/reject")
    public String rejectRequest(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            requestService.rejectRequest(id);
            redirectAttributes.addFlashAttribute("successMessage", "Adoption request rejected.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/owner/requests";
    }

    @GetMapping("/pets/{id}/vaccinations")
    public String petVaccinations(@PathVariable("id") Long id, Model model) {
        Pet pet = petService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        model.addAttribute("pet", pet);
        model.addAttribute("records", vaccinationService.getRecordsByPet(pet));
        return "owner/vaccinations";
    }

    @PostMapping("/pets/{id}/vaccinations")
    public String addVaccinationRecord(@PathVariable("id") Long id,
                                       @RequestParam("vaccineName") String vaccineName,
                                       @RequestParam("dateGiven") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateGiven,
                                       @RequestParam(value = "nextDueDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nextDueDate,
                                       @RequestParam(value = "notes", required = false) String notes,
                                       RedirectAttributes redirectAttributes) {
        Pet pet = petService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        try {
            vaccinationService.addRecord(pet, vaccineName, dateGiven, nextDueDate, notes);
            redirectAttributes.addFlashAttribute("successMessage", "Vaccination record added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/owner/pets/" + id + "/vaccinations";
    }
}
