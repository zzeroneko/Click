package com.example.final_project.entity;

import com.example.final_project.domain.BaseTimeEntity;
import com.example.final_project.domain.Gender;
import com.example.final_project.domain.Phone;
import com.example.final_project.domain.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.time.LocalDate;
import java.util.*;

@Entity
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "members",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_member_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_member_email_provider", columnNames = {"email", "provider"})
    }
)
public class Member extends BaseTimeEntity implements UserDetails, OAuth2User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 50)
  private String username;

  @Column(length = 100)
  private String password; // 소셜 로그인 시 null 허용

  @Column(length = 30)
  private String name;

  @Column(nullable = false)
  private int age;

  @Enumerated(EnumType.STRING)
  @Column(length = 10)
  private Gender gender;

  @Email
  @Column(length = 100)
  private String email;

  @Embedded
  private Phone phone;

  private LocalDate birth;

  @Column(length = 20)
  private String provider; // ex: "kakao", "google"

  @Column(nullable = false)
  private boolean agreeAd;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private Role role;

  @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @Builder.Default
  private List<Order> orders = new ArrayList<>();

  //== Security Override ==//

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority(this.role.name()));
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return true;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return true;
  }

  //== OAuth2 Override ==//

  @Override
  public Map<String, Object> getAttributes() {
    Map<String, Object> attributes = new HashMap<>();
    attributes.put("id", this.id);
    attributes.put("name", this.name);
    attributes.put("email", this.email);
    return attributes;
  }

  @Override
  public String getName() {
    return this.name;
  }

  //== 도메인 로직 ==//

  public Member update(Map<String, Object> updates) {
    Gender newGender = this.gender;
    if (updates.containsKey("gender")) {
      try {
        newGender = Gender.valueOf((String) updates.get("gender"));
      } catch (Exception e) {
        throw new IllegalArgumentException("잘못된 성별 값입니다.");
      }
    }

    LocalDate newBirth = this.birth;
    if (updates.containsKey("birth")) {
      try {
        String birthStr = (String) updates.get("birth");
        newBirth = LocalDate.parse(birthStr);
      } catch (Exception e) {
        throw new IllegalArgumentException("생년월일은 yyyy-MM-dd 형식이어야 합니다.");
      }
    }

    return this.toBuilder()
        .name((String) updates.getOrDefault("name", this.name))
        .gender(newGender)
        .birth(newBirth)
        .phone(updates.containsKey("phone")
            ? new Phone((String) updates.get("phone"))
            : this.phone)
        .agreeAd((Boolean) updates.getOrDefault("agreeAd", this.agreeAd))
        .build();
  }
}