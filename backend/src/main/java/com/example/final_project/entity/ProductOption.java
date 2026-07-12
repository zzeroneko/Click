package com.example.final_project.entity;

import com.example.final_project.domain.ProductOptionId;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "product_options",
    indexes = {@Index(name = "idx_order_item_product_option",
        columnList = "item_id, color_id, size_id")}
)
public class ProductOption {

  @EmbeddedId
  private ProductOptionId id;

  @MapsId("itemId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "item_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_product_option_item")
  )
  private Item item;

  @MapsId("colorId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "color_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_product_option_color")
  )
  private Color color;

  @MapsId("sizeId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "size_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_product_option_size")
  )
  private Size size;

  @Column(nullable = false)
  private int stock;

  public ProductOption(Item item, Color color, Size size, int stock) {
    this.item = item;
    this.color = color;
    this.size = size;
    this.stock = stock;
    this.id = new ProductOptionId(item.getId(), color.getId(), size.getId());
  }

  public void decreaseStock(int quantity) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("차감 수량은 1개 이상이어야 합니다.");
    }
    if (stock < quantity) {
      throw new IllegalStateException("재고가 부족합니다.");
    }
    stock -= quantity;
  }
}