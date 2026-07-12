package com.example.final_project.DTO;

import com.example.final_project.domain.OrderStatus;
import com.example.final_project.domain.ProductOptionId;
import com.example.final_project.entity.Order;
import com.example.final_project.entity.OrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class OrderApiDTO {
  private OrderApiDTO() {
  }

  public record CreateRequest(
      @NotBlank @Size(max = 50) String customer,
      @Size(max = 20) String postcode,
      @NotBlank @Size(max = 300) String address,
      @NotBlank @Pattern(regexp = "^[0-9+() -]{10,20}$") String phone,
      @Email @Size(max = 100) String email,
      @Size(max = 200) String deliveryRequest,
      @NotEmpty @Size(max = 50) List<@Valid LineRequest> items
  ) {
  }

  public record LineRequest(
      @NotNull Long itemId,
      @NotNull Long colorId,
      @NotNull Long sizeId,
      @Min(1) @Max(99) int quantity,
      String itemName,
      Integer price
  ) {
    public ProductOptionId optionId() {
      return new ProductOptionId(itemId, colorId, sizeId);
    }
  }

  public record VerifyRequest(
      @NotBlank
      @Pattern(regexp = "^[A-Za-z0-9._-]{1,100}$")
      String paymentId
  ) {
  }

  public record Response(
      Long id,
      String paymentId,
      int amount,
      OrderStatus status,
      ShippingSnapshot shipping,
      List<LineResponse> items,
      LocalDateTime createdAt
  ) {
    public static Response from(Order order) {
      return new Response(
          order.getId(),
          order.getPaymentId(),
          order.getAmount(),
          order.getStatus(),
          new ShippingSnapshot(
              order.getCustomer(),
              order.getPostcode(),
              order.getShippingAddress(),
              order.getShippingPhone(),
              order.getShippingEmail(),
              order.getDeliveryRequest()
          ),
          order.getOrderItems().stream().map(LineResponse::from).toList(),
          order.getCreated()
      );
    }
  }

  public record ShippingSnapshot(
      String customer,
      String postcode,
      String address,
      String phone,
      String email,
      String deliveryRequest
  ) {
  }

  public record LineResponse(
      Long itemId,
      Long colorId,
      Long sizeId,
      String itemName,
      String colorName,
      String sizeName,
      int quantity,
      int unitPrice,
      int lineAmount
  ) {
    private static LineResponse from(OrderItem orderItem) {
      ProductOptionId id = orderItem.getProductOption().getId();
      return new LineResponse(
          id.getItemId(),
          id.getColorId(),
          id.getSizeId(),
          orderItem.getItemName(),
          orderItem.getColorName(),
          orderItem.getSizeName(),
          orderItem.getQuantity(),
          orderItem.getPrice(),
          Math.multiplyExact(orderItem.getPrice(), orderItem.getQuantity())
      );
    }
  }

  public record PaymentResponse(
      String paymentId,
      OrderStatus status,
      int amount,
      boolean alreadyConfirmed
  ) {
  }
}
