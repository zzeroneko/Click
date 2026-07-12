package com.example.final_project.DTO;

import com.example.final_project.domain.Category;
import com.example.final_project.domain.Gender;
import com.example.final_project.entity.Color;
import com.example.final_project.entity.Item;
import com.example.final_project.entity.ProductOption;
import lombok.*;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDTO {

  private Long id;
  private String name;
  private int price;
  private Category category;
  private Gender gender;
  private int view;
  private List<ProductOptionDTO> productOptions;

  public static ItemDTO toDTO(Item item) {
    return ItemDTO.builder()
        .id(item.getId())
        .name(item.getName())
        .price(item.getPrice())
        .category(item.getCategory())
        .gender(item.getGender())
        .productOptions(item.getProductOptions() == null ? null :
            item.getProductOptions().stream()
                .map(ProductOptionDTO::toDTO)
                .collect(Collectors.toList()))
        .build();
  }

  public Item toEntity(Category category, Gender gender, List<String> Images) {
    return Item.builder()
        .name(name)
        .price(price)
        .category(category)
        .gender(gender)
        .build();
  }

  /* 내부 ProductOptionDTO */
  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  public static class ProductOptionDTO {
    private Color color;
    private Long sizeId;
    private String sizeName;
    private Integer stock;

    public static ProductOptionDTO toDTO(ProductOption po) {
      return ProductOptionDTO.builder()
          .color(po.getColor())
          .sizeId(po.getSize() != null ? po.getSize().getId() : null)
          .sizeName(po.getSize() != null ? po.getSize().getName() : null)
          .stock(po.getStock())
          .build();
    }
  }
}
