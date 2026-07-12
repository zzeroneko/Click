package com.example.final_project.repository;

import com.example.final_project.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

  Optional<Sale> findByItemId(Long itemId);

  List<Sale> findByActiveTrue();

  @Query("SELECT s FROM Sale s JOIN FETCH s.item WHERE s.active = true")
  List<Sale> findActiveSalesWithItems();

  Optional<Sale> findByItemIdAndActiveTrue(Long itemId);

  boolean existsByItemId(Long itemId);
} 