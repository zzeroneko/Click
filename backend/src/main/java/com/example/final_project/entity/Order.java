package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import com.example.final_project.domain.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
    name = "orders",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_order_payment_id", columnNames = "payment_id")
    },
    indexes = {
        @Index(name = "idx_order_status", columnList = "status"),
        @Index(name = "idx_order_member", columnList = "member_id"),
        @Index(name = "idx_order_address", columnList = "address_address_no, address_member_id")
    }
)
public class Order extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "payment_id", nullable = false, updatable = false, length = 100)
  private String paymentId;

  @Column(nullable = false, updatable = false)
  private int amount; // 단위: 원 (정수)

  @Column(length = 50, nullable = false, updatable = false)
  private String customer; // 수령인 이름 등

  @Column(length = 20, updatable = false)
  private String postcode;

  @Column(name = "shipping_address", nullable = false, updatable = false, length = 300)
  private String shippingAddress;

  @Column(name = "shipping_phone", nullable = false, updatable = false, length = 20)
  private String shippingPhone;

  @Column(name = "shipping_email", updatable = false, length = 100)
  private String shippingEmail;

  @Column(name = "delivery_request", updatable = false, length = 200)
  private String deliveryRequest;

  private boolean received;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private OrderStatus status;

  @Column(length = 100)
  private String invoiceNumber;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumns({
      @JoinColumn(
          name = "address_address_no",
          referencedColumnName = "address_no",
          foreignKey = @ForeignKey(name = "fk_order_address_no")
      ),
      @JoinColumn(
          name = "address_member_id",
          referencedColumnName = "member_id",
          foreignKey = @ForeignKey(name = "fk_order_address_member")
      )
  })
  private Address address;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "member_id",
      nullable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_order_member")
  )
  private Member member;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<OrderItem> orderItems = new ArrayList<>();

  public void addOrderItem(OrderItem orderItem) {
    orderItems.add(orderItem);
  }

  public void updateStatus(OrderStatus status) {
    this.status = status;
  }

  public void updateInvoiceNumber(String invoiceNumber) {
    this.invoiceNumber = invoiceNumber;
  }
}
