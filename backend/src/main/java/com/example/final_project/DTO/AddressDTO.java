package com.example.final_project.DTO;

import com.example.final_project.domain.AddressId;
import com.example.final_project.entity.Address;
import com.example.final_project.entity.Member;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressDTO {

  private String addressNo;
  private String detail;
  private String name;
  private Long memberId;
  private boolean isMain;

  public static AddressDTO fromEntity(Address address) {
    return AddressDTO.builder()
        .addressNo(address.getAddressId().getAddressNo())
        .detail(address.getDetail())
        .isMain(address.isMain())
        .memberId(address.getAddressId().getMemberId())
        .build();
  }

  public Address toEntity(Member member) {
    AddressId id = new AddressId(member.getId(), this.addressNo);
    return Address.builder()
        .addressId(id)
        .member(member)
        .detail(detail)
        .isMain(isMain)
        .build();
  }
}
