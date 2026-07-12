package com.example.final_project.service;

import com.example.final_project.entity.Review;
import com.example.final_project.repository.ReviewRepository;

public class ReviewService {

  private ReviewRepository reviewRepository;

  public void write(Review review) {
    Review temp = reviewRepository.save(review);


  }
}
