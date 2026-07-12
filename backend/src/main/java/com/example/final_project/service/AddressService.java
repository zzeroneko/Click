package com.example.final_project.service;

import com.example.final_project.DTO.AddressDTO;
import com.example.final_project.domain.AddressId;
import com.example.final_project.entity.Address;
import com.example.final_project.entity.Member;
import com.example.final_project.repository.AddressRepository;
import com.example.final_project.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {

  private final AddressRepository addressRepository;
  private final MemberRepository memberRepository;

  @Transactional(readOnly = true)
  public List<AddressDTO> getAddressesByMember(Long memberId) {
    return addressRepository.findAllByMemberId(memberId).stream()
        .map(AddressDTO::fromEntity)
        .collect(Collectors.toList());
  }

  @Transactional
  public void addAddress(AddressDTO dto, Member member) {
    Address address = Address.builder()
        .addressId(new AddressId(member.getId(), dto.getAddressNo()))  // 복합키 생성
        .member(member)
        .detail(dto.getDetail())
        .isMain(dto.isMain())
        .build();

    addressRepository.save(address);
  }

  @Transactional
  public AddressDTO updateAddress(Long memberId, String addressNo, AddressDTO dto) {
    Address address = addressRepository.findById(new AddressId(memberId, addressNo))
        .orElseThrow(() -> new IllegalArgumentException("주소를 찾을 수 없습니다."));

    address.updateDetail(dto.getDetail());
    address.updateMain(dto.isMain());

    if (dto.isMain()) {
      setMainAddress(address.getMember(), address);
    }

    return AddressDTO.fromEntity(address);
  }

  @Transactional
  public void deleteAddress(Long memberId, String addressNo) {
    Address address = addressRepository.findById(new AddressId(memberId, addressNo))
        .orElseThrow(() -> new IllegalArgumentException("주소를 찾을 수 없습니다."));

    addressRepository.delete(address);
  }

  @Transactional
  public void setMainAddress(Member member, Address newMainAddress) {
    addressRepository.findByMemberAndIsMainTrue(member)
        .ifPresent(existingMain -> {
          if (!existingMain.equals(newMainAddress)) {
            existingMain.updateMain(false);
            addressRepository.save(existingMain);
          }
        });

    newMainAddress.updateMain(true);
    addressRepository.save(newMainAddress);
  }
}
