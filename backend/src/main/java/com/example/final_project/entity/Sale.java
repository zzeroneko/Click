package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "sales", uniqueConstraints = {
    @UniqueConstraint(name = "uk_item_sale", columnNames = "item_id")
})
public class Sale extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "item_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sale_item_id"))
  private Item item;

  @Column(nullable = false)
  private int discountRate; // 할인율 (0~100)

  @Column(nullable = false)
  private int originalPrice;

  @Column(nullable = false)
  private int discountedPrice;

  @Builder.Default
  @Column(nullable = false)
  private boolean active = true;

  private LocalDateTime startDate;
  private LocalDateTime endDate;

  // 🔹 정적 팩토리 메서드
  public static Sale create(Item item, int discountRate) {
    int original = item.getPrice();
    int discounted = calculateDiscountedPrice(original, discountRate);

    return Sale.builder().item(item).discountRate(discountRate).originalPrice(original).discountedPrice(discounted).active(true).build();
  }

  // 🔹 할인율에 따라 가격 재계산
  public void updateDiscount(int rate) {
    this.discountRate = rate;
    this.originalPrice = this.item.getPrice(); // Item의 현재 가격 반영
    this.discountedPrice = calculateDiscountedPrice(this.originalPrice, rate);
  }

  public static int calculateDiscountedPrice(int price, int discountRate) {
    return Math.round(price * (1 - discountRate / 100.0f));
  }

  public void changeActive(boolean active) {
    this.active = active;
  }
}