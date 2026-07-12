package com.example.final_project.entity;

import com.example.final_project.DTO.ItemDTO;
import com.example.final_project.domain.BaseTimeEntity;
import com.example.final_project.domain.Category;
import com.example.final_project.domain.Gender;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(
    name = "items",
    indexes = {
        @Index(name = "idx_item_category", columnList = "category"),
        @Index(name = "idx_item_gender", columnList = "gender"),
        @Index(name = "idx_item_name", columnList = "name")
    }
)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Item extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(nullable = false)
  private int price;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Category category;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private Gender gender;

  @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
  @Builder.Default
  private List<ProductOption> productOptions = new ArrayList<>();

  @Column(nullable = false)
  private int view;

  public void update(ItemDTO dto) {
    this.name = dto.getName();
    this.price = dto.getPrice();
  }

  public void updateCategoryAndGender(Category category, Gender gender) {
    this.category = category;
    this.gender = gender;
  }

  public void updateProductOptions(List<ProductOption> newOptions) {
    this.productOptions.clear();
    if (newOptions != null) {
      newOptions.forEach(option -> option.setItem(this)); // 연관관계 설정
      this.productOptions.addAll(newOptions);
    }
  }
}
