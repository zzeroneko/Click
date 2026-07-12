package com.example.final_project.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
public class AddressId implements Serializable {

  private Long memberId;

  @Column(name = "address_no")
  private String addressNo;

  public AddressId(Long memberId, String addressNo) {
    this.memberId = memberId;
    this.addressNo = addressNo;
  }
}
