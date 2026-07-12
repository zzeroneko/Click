package com.example.final_project.DTO;

import com.example.final_project.domain.Gender;
import com.example.final_project.domain.Phone;
import com.example.final_project.domain.Role;
import com.example.final_project.entity.Member;
import com.example.final_project.util.DateUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDTO {
  private Long id;
  private String username;
  @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
  private String password;
  private String name;
  private String gender;
  private String email;
  private LocalDate createdDate;
  private String birth;
  private String phone;
  private String provider;
  private boolean agreeAd;
  private Role role;

  public static MemberDTO toDTO(Member member) {
    return MemberDTO.builder()
        .id(member.getId())
        .username(member.getUsername())
        .name(member.getName())
        .gender(member.getGender() == null ? null : member.getGender().name())
        .email(member.getEmail())
        .phone(member.getPhone() == null ? null : member.getPhone().format())
        .provider(member.getProvider())
        .birth(member.getBirth() == null ? null : member.getBirth().toString())
        .createdDate(member.getCreated() == null ? null : member.getCreatedDate())
        .agreeAd(member.isAgreeAd())
        .role(member.getRole())
        .build();
  }

  public static Member toEntity(MemberDTO dto) {
    int genderInt = Integer.parseInt(dto.gender);
    return Member.builder()
        .id(dto.getId())
        .username(dto.getUsername())
        .password(dto.getPassword())
        .name(dto.getName())
        .birth(DateUtil.parseDate6(dto.getBirth(), genderInt))
        .gender(Gender.from(genderInt))
        .phone(new Phone(dto.getPhone()))
        .email(dto.getEmail())
        .provider(dto.getProvider())
        .agreeAd(dto.isAgreeAd())
        .role(Role.ROLE_USER)
        .build();
  }
}
