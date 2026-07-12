package com.example.final_project.repository;

import com.example.final_project.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

  public Review findAllByMember_Id(Long member_Id);
}
