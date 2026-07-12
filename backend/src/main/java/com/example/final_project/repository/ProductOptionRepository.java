package com.example.final_project.repository;

import com.example.final_project.domain.ProductOptionId;
import com.example.final_project.entity.ProductOption;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface ProductOptionRepository extends JpaRepository<ProductOption, ProductOptionId> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT po FROM ProductOption po " +
      "JOIN FETCH po.item JOIN FETCH po.color JOIN FETCH po.size WHERE po.id = :id")
  Optional<ProductOption> findByIdForUpdate(ProductOptionId id);

  @Modifying
  @Transactional
  @Query("DELETE FROM ProductOption po WHERE po.item.id = :itemId")
  void deleteByItemId(Long itemId);
} 