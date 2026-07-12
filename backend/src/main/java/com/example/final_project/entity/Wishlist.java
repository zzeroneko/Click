package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import com.example.final_project.domain.WishlistId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wishlist extends BaseTimeEntity {

  @EmbeddedId
  private WishlistId id;

  @MapsId("itemId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "item_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_wishlist_item")
  )
  private Item item;

  @MapsId("memberId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "member_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_wishlist_member")
  )
  private Member member;

}