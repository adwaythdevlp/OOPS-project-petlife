package com.petadoption.service;

import com.petadoption.model.Adopter;
import com.petadoption.model.Pet;
import com.petadoption.model.Review;
import com.petadoption.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public Review addReview(Adopter adopter, Pet pet, Integer rating, String comment) {
        if (reviewRepository.existsByPetAndAdopter(pet, adopter)) {
            throw new IllegalStateException("You have already submitted a review for this pet.");
        }
        Review review = new Review(adopter, pet, rating, comment);
        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByPet(Pet pet) {
        return reviewRepository.findByPet(pet);
    }

    public List<Review> getReviewsByAdopter(Adopter adopter) {
        return reviewRepository.findByAdopter(adopter);
    }

    public Optional<Review> getReviewByPetAndAdopter(Pet pet, Adopter adopter) {
        return reviewRepository.findByPetAndAdopter(pet, adopter);
    }
}
