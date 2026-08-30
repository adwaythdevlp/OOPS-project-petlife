package com.petadoption.controller;

import com.petadoption.service.PetService;
import com.petadoption.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PetService petService;
    private final UserService userService;

    public HomeController(PetService petService, UserService userService) {
        this.petService = petService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredPets", petService.getPublicAvailablePets());
        model.addAttribute("totalPets", petService.countTotalPets());
        model.addAttribute("totalAdopted", petService.countAdoptedPets());
        model.addAttribute("totalUsers", userService.totalUsers());
        return "index";
    }
}
