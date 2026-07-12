package com.example.final_project.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "order_items", indexes = {
    @Index(name = "idx_order_item_product_option", columnList = "color_id, item_id, size_id"),
    @Index(name = "idx_order_item_order", columnList = "order_id"),
    @Index(name = "idx_order_item_member", columnList = "member_id")
})
public class OrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, updatable = false)
  private int quantity;

  @Column(nullable = false, updatable = false)
  private int price;

  @Column(name = "item_name", nullable = false, updatable = false, length = 100)
  private String itemName;

  @Column(name = "color_name", nullable = false, updatable = false, length = 100)
  private String colorName;

  @Column(name = "size_name", nullable = false, updatable = false, length = 100)
  private String sizeName;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "member_id",
      nullable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_order_item_member")
  )
  private Member member;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "order_id",
      nullable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_order_item_order")
  )
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumns({
      @JoinColumn(name = "color_id", referencedColumnName = "color_id", nullable = false, updatable = false),
      @JoinColumn(name = "item_id", referencedColumnName = "item_id", nullable = false, updatable = false),
      @JoinColumn(name = "size_id", referencedColumnName = "size_id", nullable = false, updatable = false)
  })
  private ProductOption productOption;
}