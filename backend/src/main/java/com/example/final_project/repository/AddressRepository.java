package com.example.final_project.repository;

import com.example.final_project.entity.Address;
import com.example.final_project.entity.Member;
import com.example.final_project.domain.AddressId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, AddressId> {

  List<Address> findAllByMemberId(Long memberId);

  Optional<Address> findByMemberAndIsMainTrue(Member member);
}
