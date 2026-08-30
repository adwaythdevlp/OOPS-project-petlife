package com.petadoption.controller;

import com.petadoption.model.*;
import com.petadoption.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/adopter")
public class AdopterController {

    private final UserService userService;
    private final AdoptionRequestService requestService;
    private final ReviewService reviewService;
    private final PetService petService;

    public AdopterController(UserService userService, AdoptionRequestService requestService,
                             ReviewService reviewService, PetService petService) {
        this.userService = userService;
        this.requestService = requestService;
        this.reviewService = reviewService;
        this.petService = petService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Adopter adopter = (Adopter) userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        List<AdoptionRequest> requests = requestService.getRequestsByAdopter(adopter);
        
        List<AdoptionRequest> approvedRequests = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.APPROVED)
                .toList();

        model.addAttribute("adopter", adopter);
        model.addAttribute("requests", requests);
        model.addAttribute("approvedRequests", approvedRequests);

        return "adopter/dashboard";
    }

    @PostMapping("/review")
    public String submitReview(@RequestParam("petId") Long petId,
                               @RequestParam("rating") Integer rating,
                               @RequestParam("comment") String comment,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        Adopter adopter = (Adopter) userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        Pet pet = petService.findById(petId)
                .orElseThrow(() -> new IllegalArgumentException("Pet not found"));

        try {
            reviewService.addReview(adopter, pet, rating, comment);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you! Review submitted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/adopter/dashboard";
    }

    @GetMapping("/profile")
    public String editProfile(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("user", user);
        return "adopter/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam("name") String name,
                                @RequestParam("phone") String phone,
                                @RequestParam(value = "newPassword", required = false) String newPassword,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        try {
            userService.updateUserProfile(user.getId(), name, phone, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/adopter/profile";
    }
}
