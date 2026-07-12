package com.example.final_project.entity;

import com.example.final_project.domain.ImageId;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(
    name = "images",
    uniqueConstraints = {
        @UniqueConstraint(name = "main_image", columnNames = {"item_id", "main"})
    },
    indexes = {
        @Index(name = "idx_image_item", columnList = "item_id"),
        @Index(name = "idx_image_main", columnList = "main")
    }
)
public class Image {

  @EmbeddedId
  private ImageId id;

  @MapsId("itemId")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "item_id",
      foreignKey = @ForeignKey(name = "fk_image_item")
  )
  private Item item;

  @Column(nullable = false)
  private String url;

  @Column(nullable = false)
  private boolean main;

  protected Image() {
  }

  public Image(Item item, long imageOrder, String url, boolean main) {
    this.item = item;
    this.id = new ImageId(item.getId(), imageOrder);
    this.url = url;
    this.main = main;
  }
}
