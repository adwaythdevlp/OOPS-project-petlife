package com.petadoption.controller;

import com.petadoption.model.Role;
import com.petadoption.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final PetService petService;
    private final AdoptionRequestService requestService;

    public AdminController(UserService userService, PetService petService, AdoptionRequestService requestService) {
        this.userService = userService;
        this.petService = petService;
        this.requestService = requestService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalPets", petService.countTotalPets());
        model.addAttribute("totalAdopted", petService.countAdoptedPets());
        model.addAttribute("pendingPetApprovals", petService.countPendingApprovalPets());
        model.addAttribute("pendingAdoptionRequests", requestService.countPendingRequests());
        model.addAttribute("totalUsers", userService.totalUsers());
        model.addAttribute("ownerCount", userService.countByRole(Role.OWNER));
        model.addAttribute("adopterCount", userService.countByRole(Role.ADOPTER));
        model.addAttribute("adminCount", userService.countByRole(Role.ADMIN));

        model.addAttribute("pendingPets", petService.getPendingAdminApprovalPets());

        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(value = "query", required = false) String query, Model model) {
        model.addAttribute("users", userService.searchUsers(query));
        model.addAttribute("query", query);
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User account deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/pets")
    public String pets(Model model) {
        model.addAttribute("pets", petService.getAllPets());
        return "admin/pets";
    }

    @PostMapping("/pets/{id}/approve")
    public String approvePet(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            petService.approvePetListing(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pet listing APPROVED and is now publicly visible.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/pets";
    }

    @PostMapping("/pets/{id}/reject")
    public String rejectPet(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            petService.rejectPetListing(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pet listing REJECTED.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/pets";
    }

    @PostMapping("/pets/{id}/delete")
    public String deletePet(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            petService.deletePet(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pet listing deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/pets";
    }

    @GetMapping("/requests")
    public String requests(Model model) {
        model.addAttribute("requests", requestService.getAllRequests());
        return "admin/requests";
    }
}
