package com.example.final_project.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ProductOptionId implements Serializable {

  @Column(name = "item_id", nullable = false)
  private Long itemId;

  @Column(name = "color_id", nullable = false)
  private Long colorId;

  @Column(name = "size_id", nullable = false)
  private Long sizeId;
}