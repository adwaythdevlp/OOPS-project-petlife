package com.petadoption.util;

import com.petadoption.model.*;
import com.petadoption.repository.*;
import com.petadoption.service.PetService;
import com.petadoption.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final PetService petService;
    private final UserRepository userRepository;
    private final PetRepository petRepository;

    public DataInitializer(UserService userService, PetService petService,
                           UserRepository userRepository, PetRepository petRepository) {
        this.userService = userService;
        this.petService = petService;
        this.userRepository = userRepository;
        this.petRepository = petRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Seed Admin Account if not existing
        Optional<User> adminOpt = userService.findByEmail("admin@petcare.com");
        if (adminOpt.isEmpty()) {
            userService.registerUser("System Admin", "admin@petcare.com", "admin123", "+1234567890", Role.ADMIN);
            System.out.println(">>> SEEDED ADMIN ACCOUNT: admin@petcare.com / admin123");
        }

        // 2. Seed Demo Data if no pets exist
        if (petRepository.count() == 0) {
            Owner owner1 = (Owner) userService.findByEmail("shelter@paws.org").orElseGet(() ->
                    (Owner) userService.registerUser("Happy Paws Shelter", "shelter@paws.org", "owner123", "+1987654321", Role.OWNER)
            );

            Owner owner2 = (Owner) userService.findByEmail("john.owner@gmail.com").orElseGet(() ->
                    (Owner) userService.registerUser("John Doe", "john.owner@gmail.com", "owner123", "+1987000111", Role.OWNER)
            );

            Adopter adopter1 = (Adopter) userService.findByEmail("alice@gmail.com").orElseGet(() ->
                    (Adopter) userService.registerUser("Alice Smith", "alice@gmail.com", "adopter123", "+1555123456", Role.ADOPTER)
            );

            // Seed Sample Pets
            Pet pet1 = petService.createPetListing(
                    "Dog", "Max", "Golden Retriever", 2, "Male", "Fully Vaccinated", "New York, NY",
                    "Friendly, energetic Golden Retriever who loves swimming and playing fetch with kids.",
                    "https://images.unsplash.com/photo-1552053831-71594a27632d?w=600&auto=format&fit=crop&q=60",
                    owner1
            );
            petService.approvePetListing(pet1.getId());

            Pet pet2 = petService.createPetListing(
                    "Cat", "Luna", "Siamese", 1, "Female", "Vaccinated & Neutered", "Brooklyn, NY",
                    "Gentle and affectionate indoor Siamese kitten. Loves cuddling and purring on warm laps.",
                    "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=600&auto=format&fit=crop&q=60",
                    owner1
            );
            petService.approvePetListing(pet2.getId());

            Pet pet3 = petService.createPetListing(
                    "Rabbit", "Barnaby", "Holland Lop", 1, "Male", "Up to Date", "Boston, MA",
                    "Adorable flop-eared rabbit. Soft fur, calm personality, loves fresh carrots and greens.",
                    "https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?w=600&auto=format&fit=crop&q=60",
                    owner2
            );
            petService.approvePetListing(pet3.getId());

            Pet pet4 = petService.createPetListing(
                    "Bird", "Rio", "Macaw", 3, "Male", "Health Checked", "Miami, FL",
                    "Colorful Macaw with high vocal ability. Can speak basic greetings and loves interactive toys.",
                    "https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=600&auto=format&fit=crop&q=60",
                    owner2
            );
            petService.approvePetListing(pet4.getId());

            System.out.println(">>> SEEDED DEMO USERS AND PET LISTINGS SUCCESSFULLY");
        }
    }
}
