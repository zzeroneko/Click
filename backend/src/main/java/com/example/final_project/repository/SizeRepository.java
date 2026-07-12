package com.example.final_project.repository;

import com.example.final_project.entity.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SizeRepository extends JpaRepository<Size, Long> {
  Optional<Size> findByName(String name);

  boolean existsByNameIgnoreCase(String name);
} 