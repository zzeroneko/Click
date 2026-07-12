package com.example.final_project.service;

import com.example.final_project.DTO.AddressDTO;
import com.example.final_project.domain.AddressId;
import com.example.final_project.repository.AddressRepository;
import com.example.final_project.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceSecurityTest {

  @Mock
  private AddressRepository addressRepository;

  @Mock
  private MemberRepository memberRepository;

  @InjectMocks
  private AddressService addressService;

  @Test
  void updateLooksUpAddressByAuthenticatedMemberAndAddressNumber() {
    AddressId authenticatedMemberAddress = new AddressId(1L, "address-1");
    AddressDTO update = AddressDTO.builder()
        .addressNo("address-1")
        .detail("updated")
        .build();
    when(addressRepository.findById(authenticatedMemberAddress)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.updateAddress(1L, "address-1", update))
        .isInstanceOf(IllegalArgumentException.class);

    verify(addressRepository).findById(authenticatedMemberAddress);
  }

  @Test
  void deleteLooksUpAddressByAuthenticatedMemberAndAddressNumber() {
    AddressId authenticatedMemberAddress = new AddressId(1L, "address-1");
    when(addressRepository.findById(authenticatedMemberAddress)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.deleteAddress(1L, "address-1"))
        .isInstanceOf(IllegalArgumentException.class);

    verify(addressRepository).findById(authenticatedMemberAddress);
  }
}
