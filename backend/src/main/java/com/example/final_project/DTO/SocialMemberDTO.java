package com.example.final_project.DTO;

import com.example.final_project.domain.Gender;
import com.example.final_project.domain.Phone;
import com.example.final_project.domain.Role;
import com.example.final_project.entity.Member;
import com.example.final_project.util.DateUtil;
import com.example.final_project.util.MapUtil;
import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialMemberDTO {

  private String username;
  private String name;
  private String email;
  private String phone;
  private String birth;     // "yyMMdd" 형식
  private String gender;       // 주민번호 기준 성별코드 (1~4)
  private String provider;
  private boolean agreeAd;

  /** 🔹 소셜 사용자 Map → DTO 변환 */
  public static SocialMemberDTO toDTO(String provider, Map<String, Object> attributes) {
    try {
      SocialMemberDTO parsed = MapUtil.parseSocialMember(provider, attributes);
      return from(parsed);
    } catch (Exception e) {
      throw new RuntimeException("SocialMemberDTO 생성 중 오류: " + e.getMessage(), e);
    }
  }

  /** 🔹 MemberDTO → SocialMemberDTO 변환 */
  public static SocialMemberDTO from(MemberDTO dto) {
    return SocialMemberDTO.builder()
        .username(dto.getUsername())
        .name(dto.getName())
        .email(dto.getEmail())
        .phone(dto.getPhone())
        .birth(dto.getBirth())
        .gender(DateUtil.toGenderCode(dto.getGender(), dto.getBirth()))
        .provider(dto.getProvider())
        .agreeAd(dto.isAgreeAd())
        .build();
  }

  /** 🔹 SocialMemberDTO 복사 생성자 */
  public static SocialMemberDTO from(SocialMemberDTO dto) {
    return SocialMemberDTO.builder()
        .username(dto.username)
        .name(dto.name)
        .email(dto.email)
        .phone(dto.phone)
        .birth(dto.birth)
        .gender(dto.gender)
        .provider(dto.provider)
        .agreeAd(dto.agreeAd)
        .build();
  }

  /** 🔹 디버깅용 Map 변환 */
  public Map<String, Object> toMap() {
    Map<String, Object> map = new HashMap<>();
    MapUtil.putIfNotNull(map, "username", username);
    MapUtil.putIfNotNull(map, "provider", provider);
    MapUtil.putIfNotNull(map, "name", name);
    MapUtil.putIfNotNull(map, "email", email);
    MapUtil.putIfNotNull(map, "phone", phone);
    MapUtil.putIfNotNull(map, "birth", birth);
    MapUtil.putIfNotNull(map, "gender", gender);
    return map;
  }
}
