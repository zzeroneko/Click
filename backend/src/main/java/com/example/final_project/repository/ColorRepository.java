package com.example.final_project.repository;

import com.example.final_project.entity.Color;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColorRepository extends JpaRepository<Color, Long> {
  boolean existsByName(String name);
}
