package com.example.final_project.entity;

import com.example.final_project.domain.AddressId;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Entity
@Table(
    name = "addresses",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_member_main_address",
        columnNames = {"member_id", "is_main"}
    ),
    indexes = {
        @Index(name = "idx_address_member", columnList = "address_no, member_id")
    }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Address {

  @EmbeddedId
  private AddressId addressId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @MapsId("memberId")
  @JoinColumn(
      name = "member_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_address_member")
  )
  private Member member;

  @Column(nullable = false, length = 200)
  private String detail;

  @Column(name = "is_main", nullable = false)
  private boolean isMain;

  public void updateDetail(String detail) {
    this.detail = detail;
  }

  public void updateMain(boolean isMain) {
    this.isMain = isMain;
  }
}
