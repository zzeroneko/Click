package com.example.final_project.repository;

import com.example.final_project.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {
  @Query("SELECT DISTINCT i FROM Item i " +
      "LEFT JOIN FETCH i.productOptions po " +
      "LEFT JOIN FETCH po.color " +
      "LEFT JOIN FETCH po.size " +
      "WHERE i.id = :id")
  Optional<Item> findByIdWithDetails(Long id);
}