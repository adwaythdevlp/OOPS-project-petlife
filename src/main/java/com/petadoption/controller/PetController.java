package com.petadoption.controller;

import com.petadoption.model.*;
import com.petadoption.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final UserService userService;
    private final AdoptionRequestService requestService;
    private final ReviewService reviewService;

    public PetController(PetService petService, UserService userService,
                         AdoptionRequestService requestService, ReviewService reviewService) {
        this.petService = petService;
        this.userService = userService;
        this.requestService = requestService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public String browsePets(@RequestParam(value = "species", required = false) String species,
                             @RequestParam(value = "breed", required = false) String breed,
                             @RequestParam(value = "gender", required = false) String gender,
                             @RequestParam(value = "location", required = false) String location,
                             @RequestParam(value = "minAge", required = false) Integer minAge,
                             @RequestParam(value = "maxAge", required = false) Integer maxAge,
                             Model model) {

        List<Pet> pets = petService.filterPublicPets(species, breed, gender, location, minAge, maxAge);

        model.addAttribute("pets", pets);
        model.addAttribute("species", species);
        model.addAttribute("breed", breed);
        model.addAttribute("gender", gender);
        model.addAttribute("location", location);
        model.addAttribute("minAge", minAge);
        model.addAttribute("maxAge", maxAge);

        return "pets/browse";
    }

    @GetMapping("/{id}")
    public String petDetail(@PathVariable("id") Long id, Model model, Authentication authentication) {
        Pet pet = petService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found with ID: " + id));

        model.addAttribute("pet", pet);
        model.addAttribute("speciesInfo", pet.displayPetInfo());
        model.addAttribute("reviews", reviewService.getReviewsByPet(pet));

        boolean canRequestAdoption = false;
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            Optional<User> userOpt = userService.findByEmail(email);
            if (userOpt.isPresent() && userOpt.get() instanceof Adopter && pet.getStatus() == PetStatus.AVAILABLE) {
                canRequestAdoption = true;
            }
        }
        model.addAttribute("canRequestAdoption", canRequestAdoption);

        return "pets/detail";
    }

    @PostMapping("/{id}/request")
    public String submitAdoptionRequest(@PathVariable("id") Long id,
                                        @RequestParam("message") String message,
                                        Authentication authentication,
                                        RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!(user instanceof Adopter)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Only registered Adopters can request adoption.");
            return "redirect:/pets/" + id;
        }

        Pet pet = petService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        try {
            requestService.submitRequest(pet, (Adopter) user, message);
            redirectAttributes.addFlashAttribute("successMessage", "Adoption request submitted successfully!");
            return "redirect:/adopter/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/pets/" + id;
        }
    }
}
