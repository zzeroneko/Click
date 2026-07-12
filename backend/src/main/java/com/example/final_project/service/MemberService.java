package com.example.final_project.service;

import com.example.final_project.DTO.MemberDTO;
import com.example.final_project.domain.Role;
import com.example.final_project.entity.Member;
import com.example.final_project.entity.Order;
import com.example.final_project.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberService implements UserDetailsService {

  private final MemberRepository mem;
  private final BCryptPasswordEncoder passwordEncoder;

  // 🔹 일반 로그인
  public Authentication login(String username, String password) {
    Member member = mem.findByUsernameAndProviderIsNull(username)
        .orElseThrow(() -> new IllegalArgumentException("아이디 또는 비밀번호가 일치하지 않습니다."));

    if (!passwordEncoder.matches(password, member.getPassword())) {
      throw new IllegalArgumentException("아이디 또는 비밀번호가 일치하지 않습니다.");
    }

    return authenticate(member);
  }

  // 🔹 회원가입
  public Member signup(MemberDTO dto) {
    boolean isSocial = dto.getProvider() != null && !dto.getProvider().isBlank();

    if (isSocial) {
      if (mem.existsByEmailAndProvider(dto.getEmail(), dto.getProvider())) {
        throw new IllegalArgumentException("이미 가입된 소셜 계정입니다.");
      }
    } else {
      if (mem.existsByUsername(dto.getUsername())) {
        throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
      }
      if (mem.existsByEmail(dto.getEmail())) {
        throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
      }
      if (dto.getPassword() != null) dto.setPassword(passwordEncoder.encode(dto.getPassword()));
    }

    return mem.save(MemberDTO.toEntity(dto));
  }


  // 🔹 회원 정보 수정
  public Member update(Long memberId, Map<String, Object> updates) {
    Member member = mem.findById(memberId)
        .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

    Member updated = member.update(updates); // ← 핵심

    return mem.save(updated);
  }

  // 🔹 관리자 등록
  public void registerAdmin(String username, String password) {
    if (mem.existsByUsername(username)) {
      System.out.println("⚠️ 관리자 계정 이미 존재: " + username);
      return;
    }

    Member admin = Member.builder()
        .username(username)
        .password(passwordEncoder.encode(password))
        .role(Role.ROLE_ADMIN)
        .build();
    mem.save(admin);
    System.out.println("✅ 기본 관리자 계정 생성 완료: " + username);
  }

  // 🔹 사용자 목록 + 총 주문 금액 계산
  public List<MemberDTO> getAllMembersWithTotalAmount() {
    return mem.findAll().stream()
        .map(member -> {
          int total = Optional.ofNullable(member.getOrders())
              .orElse(Collections.emptyList())
              .stream()
              .mapToInt(Order::getAmount)
              .sum();
          return MemberDTO.toDTO(member);
        })
        .collect(Collectors.toList());
  }

  // 🔹 인증 세션 설정
  private Authentication authenticate(Member member) {
    Authentication auth = new UsernamePasswordAuthenticationToken(
        member, null, member.getAuthorities()
    );
    SecurityContextHolder.getContext().setAuthentication(auth);
    return auth;
  }

  // 🔹 Spring Security 사용자 조회 (이름 기준)
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return mem.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username));
  }

  public boolean usernameExists(String username) {
    return mem.existsByUsername(username);
  }

  public void deleteById(Long memberId) {
    mem.deleteById(memberId);
  }

  public Member loadUserByEmailAndProvider(String email, String provider) {
    return mem.findByEmailAndProvider(email, provider)
        .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + email));
  }

  public Member findByEmail(String email, String provider) {
    return mem.findByEmailAndProvider(email, provider)
        .orElseThrow(() -> new RuntimeException("회원 정보를 찾을 수 없습니다."));
  }

}