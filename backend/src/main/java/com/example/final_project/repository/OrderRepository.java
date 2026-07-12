package com.example.final_project.repository;

import com.example.final_project.entity.Order;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

  @EntityGraph(attributePaths = {"orderItems", "orderItems.productOption"})
  List<Order> findAllByMemberIdOrderByCreatedDesc(Long memberId);

  @EntityGraph(attributePaths = {"orderItems", "orderItems.productOption"})
  Optional<Order> findByPaymentIdAndMemberId(String paymentId, Long memberId);

  @EntityGraph(attributePaths = {"orderItems", "orderItems.productOption"})
  Optional<Order> findByIdAndMemberId(Long id, Long memberId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT o FROM Order o WHERE o.paymentId = :paymentId")
  Optional<Order> findByPaymentIdForUpdate(String paymentId);

  boolean existsByPaymentId(String paymentId);

  @Query("SELECT o FROM Order o ORDER BY o.created DESC LIMIT 5")
  List<Order> findTop5ByOrderByDateDesc();

  @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Order o")
  Long sumAmount();

  @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Order o WHERE DATE(o.created) = :today")
  Long sumTodaySales(LocalDate today);

  @Query("SELECT FUNCTION('DATE_FORMAT', o.created, '%Y-%m') as month, COALESCE(SUM(o.amount), 0) as amount FROM Order o GROUP BY month ORDER BY month DESC")
  List<Object[]> findMonthlySales();
}