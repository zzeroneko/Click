package com.example.final_project.DTO;

import com.example.final_project.entity.Sale;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class SaleDTO {
  private Long id;
  private Long itemId;
  private String itemName;
  private Integer discountRate;
  private Integer originalPrice;
  private Integer discountedPrice;
  private boolean active;
  private LocalDateTime createdDateTime;
  private LocalDateTime updatedDateTime;
  private LocalDateTime startDate;
  private LocalDateTime endDate;

  public static SaleDTO from(Sale sale) {
    return SaleDTO.builder().id(sale.getId()).itemId(sale.getItem().getId()).itemName(sale.getItem().getName()).discountRate(sale.getDiscountRate()).originalPrice(sale.getOriginalPrice()).discountedPrice(sale.getDiscountedPrice()).active(sale.isActive()).createdDateTime(sale.getCreated()).updatedDateTime(sale.getUpdated()).startDate(sale.getStartDate()).endDate(sale.getEndDate()).build();
  }
} 