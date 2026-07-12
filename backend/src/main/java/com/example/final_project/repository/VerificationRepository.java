package com.example.final_project.repository;

import com.example.final_project.entity.Verification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface VerificationRepository extends JpaRepository<Verification, Long> {
  Optional<Verification> findByEmail(String email);
  void deleteByVerifiedTrueOrExpiresAtBefore(LocalDateTime now);
}