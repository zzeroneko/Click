package com.example.final_project.controller;

import com.example.final_project.DTO.AddressDTO;
import com.example.final_project.DTO.MemberDTO;
import com.example.final_project.entity.Member;
import com.example.final_project.security.ClientIpResolver;
import com.example.final_project.security.InMemoryRequestThrottle;
import com.example.final_project.service.AddressService;
import com.example.final_project.service.MemberService;
import com.example.final_project.service.VerificationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

  private final MemberService memberService;
  private final VerificationService verificationService;
  private final AddressService addressService;
  private final InMemoryRequestThrottle requestThrottle;
  private final ClientIpResolver clientIpResolver;

  @GetMapping("/csrf")
  public CsrfResponse csrf(CsrfToken csrfToken) {
    return new CsrfResponse(
        csrfToken.getToken(),
        csrfToken.getHeaderName(),
        csrfToken.getParameterName()
    );
  }

  @PostMapping("/send-email")
  public ResponseEntity<?> sendEmail(
      @RequestBody AuthRequest.Email request,
      HttpServletRequest servletRequest
  ) {
    String clientIp = clientIpResolver.resolve(servletRequest);
    requestThrottle.checkEmailRequest(clientIp, request.getEmail());
    try {
      verificationService.sendVerificationEmail(request.getEmail());
      return ResponseEntity.ok("인증 이메일 전송 완료");
    } catch (Exception e) {
      log.error("Failed to send verification email", e);
      return ResponseEntity.status(500).body("인증 이메일 전송 실패");
    }
  }

  @PostMapping("/verify-code")
  public ResponseEntity<?> verifyCode(
      @RequestBody AuthRequest.Verify request,
      HttpServletRequest servletRequest
  ) {
    requestThrottle.checkVerificationAttempt(clientIpResolver.resolve(servletRequest));
    try {
      verificationService.verifyCode(request.getEmail(), request.getCode());
      return ResponseEntity.ok("이메일 인증 성공");
    } catch (RuntimeException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody MemberDTO dto, HttpServletRequest request) {
    String clientIp = clientIpResolver.resolve(request);
    requestThrottle.checkLogin(clientIp, dto.getUsername());
    try {
      Authentication authentication = memberService.login(dto.getUsername(), dto.getPassword());
      SecurityContextHolder.getContext().setAuthentication(authentication);

      return ResponseEntity.ok("로그인 성공");
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(401).body(e.getMessage());
    }
  }

  @PostMapping("/signup")
  public ResponseEntity<?> signup(@RequestBody MemberDTO dto) {
    try {
      Member member = memberService.signup(dto);

      Authentication authentication = new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities());
      SecurityContextHolder.getContext().setAuthentication(authentication);

      return ResponseEntity.ok("회원가입 성공");
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  @GetMapping("/check-username")
  public ResponseEntity<Boolean> checkUsername(@RequestParam String username) {
    boolean exists = memberService.usernameExists(username);
    return ResponseEntity.ok(!exists);
  }

  @GetMapping("/load")
  public ResponseEntity<?> loadUser(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
    }

    Object principal = authentication.getPrincipal();

    if (principal instanceof Member member) {
      boolean isGuest = member.getAuthorities().stream()
          .anyMatch(auth -> auth.getAuthority().equals("ROLE_GUEST"));

      if (isGuest) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("회원가입이 완료되지 않았습니다.");
      }

      return ResponseEntity.ok(MemberDTO.toDTO(member));
    }

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("지원하지 않는 인증 방식입니다.");
  }


  @PostMapping("/logout")
  public ResponseEntity<?> logout(HttpServletRequest request) throws ServletException {
    request.logout();
    return ResponseEntity.ok("로그아웃 완료");
  }

  @PutMapping("/update")
  public ResponseEntity<?> update(Authentication authentication, @RequestBody AuthRequest.Update request) {
    if (authentication == null || !authentication.isAuthenticated()) {
      return ResponseEntity.status(401).body("인증 정보가 없습니다. 다시 로그인해주세요.");
    }

    Object principal = authentication.getPrincipal();
    if (!(principal instanceof Member currentUser)) {
      return ResponseEntity.status(403).body("잘못된 인증 사용자입니다.");
    }

    Member updated = memberService.update(currentUser.getId(), Map.of(
        "name", request.getName(),
        "gender", request.getGender(),
        "birth", request.getBirth(),
        "phone", request.getPhone(),
        "agreeAd", request.isAgreeAd()
    ));

    return ResponseEntity.ok(MemberDTO.toDTO(updated));
  }

  @DeleteMapping("/withdraw")
  public ResponseEntity<?> deleteAccount(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
    }

    Object principal = authentication.getPrincipal();
    Long memberId = null;

    if (principal instanceof Member member) {
      memberId = member.getId();
    } else {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("알 수 없는 사용자");
    }

    try {
      memberService.deleteById(memberId);
      return ResponseEntity.ok("회원 탈퇴가 완료되었습니다.");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("탈퇴 중 오류 발생: %s".formatted(e.getMessage()));
    }
  }

  @GetMapping("/members")
  public List<MemberDTO> getAllMembers() {
    return memberService.getAllMembersWithTotalAmount();
  }

  @GetMapping("/address")
  public ResponseEntity<List<AddressDTO>> getAddresses(Authentication authentication) {
    Member member = getMemberOrThrow(authentication);
    return ResponseEntity.ok(addressService.getAddressesByMember(member.getId()));
  }

  @PostMapping("/address")
  public ResponseEntity<?> addAddress(@RequestBody AddressDTO dto, @AuthenticationPrincipal Member member) {
    try {
      addressService.addAddress(dto, member);
      return ResponseEntity.ok("주소 등록 성공");
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
  }

  @PutMapping("/address/{addressNo}")
  public ResponseEntity<?> updateAddress(Authentication authentication,
                                         @PathVariable String addressNo,
                                         @RequestBody AddressDTO dto) {
    try {
      Member member = getMemberOrThrow(authentication);
      AddressDTO updated = addressService.updateAddress(member.getId(), addressNo, dto);
      return ResponseEntity.ok(updated);
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("주소 수정 실패: " + e.getMessage());
    }
  }

  @DeleteMapping("/address/{addressNo}")
  public ResponseEntity<?> deleteAddress(Authentication authentication,
                                         @PathVariable String addressNo) {
    try {
      Member member = getMemberOrThrow(authentication);
      addressService.deleteAddress(member.getId(), addressNo);
      return ResponseEntity.ok("삭제 완료");
    } catch (Exception e) {
      return ResponseEntity.internalServerError().body("삭제 실패: " + e.getMessage());
    }
  }

  private Member getMemberOrThrow(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()) {
      throw new RuntimeException("로그인이 필요합니다.");
    }
    Object principal = authentication.getPrincipal();
    if (!(principal instanceof Member member)) {
      throw new RuntimeException("잘못된 인증 사용자입니다.");
    }
    return member;
  }

  @GetMapping("/docs/{type}")
  public ResponseEntity<Resource> openPDF(@PathVariable String type) throws IOException {
    Path rootDir = Paths.get("src/main/resources/static/docs").toAbsolutePath().normalize();
    Path targetPath = rootDir.resolve("%sPolicy.pdf".formatted(type)).normalize();

    if (!targetPath.startsWith(rootDir)) {
      throw new SecurityException("허용되지 않은 경로 접근입니다.");
    }

    if (!Files.exists(targetPath)) {
      throw new FileNotFoundException("요청한 문서를 찾을 수 없습니다.");
    }

    Resource resource = new InputStreamResource(Files.newInputStream(targetPath));
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_PDF)
        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + targetPath.getFileName())
        .body(resource);
  }

  public record CsrfResponse(String token, String headerName, String parameterName) {
  }

  public static class AuthRequest {

    @Getter
    @Setter
    public static class Email {
      private String email;
    }

    @Getter
    @Setter
    public static class Verify {
      private String email;
      private String code;
    }

    @Getter
    @Setter
    public static class Update {
      private String name;
      private String gender;
      private String birth;
      private String phone;
      private boolean agreeAd;
    }
  }
}
