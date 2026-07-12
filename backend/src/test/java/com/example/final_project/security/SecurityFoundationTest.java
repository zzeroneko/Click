package com.example.final_project.security;

import com.example.final_project.DTO.MemberDTO;
import com.example.final_project.config.SecurityConfig;
import com.example.final_project.controller.AuthController;
import com.example.final_project.domain.Gender;
import com.example.final_project.domain.Phone;
import com.example.final_project.domain.Role;
import com.example.final_project.entity.Member;
import com.example.final_project.handler.SocialSuccessHandler;
import com.example.final_project.service.AddressService;
import com.example.final_project.service.MemberService;
import com.example.final_project.service.SocialMemberService;
import com.example.final_project.service.VerificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
    AuthController.class,
    SecurityTestController.class
})
@Import({
    SecurityConfig.class,
    ClientIpResolver.class,
    InMemoryRequestThrottle.class,
    ApiExceptionHandler.class
})
@TestPropertySource(properties = {
    "frontend.url.user=http://localhost:5173",
    "security.cors.allowed-origins=http://localhost:5173,http://localhost:5174",
    "security.csrf.cookie-secure=false",
    "security.client-ip.trusted-proxies=172.30.0.10/32",
    "security.throttle.login.max-requests=2",
    "security.throttle.login.window=PT1H",
    "security.throttle.email-request.max-requests=2",
    "security.throttle.email-request.window=PT1H",
    "security.throttle.verification-attempt.max-requests=2",
    "security.throttle.verification-attempt.window=PT1H"
})
class SecurityFoundationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private MemberService memberService;

  @MockitoBean
  private VerificationService verificationService;

  @MockitoBean
  private AddressService addressService;

  @MockitoBean
  private SocialMemberService socialMemberService;

  @MockitoBean
  private SocialSuccessHandler socialSuccessHandler;

  @MockitoBean
  private ClientRegistrationRepository clientRegistrationRepository;

  @MockitoBean(name = "jpaMappingContext")
  private JpaMetamodelMappingContext jpaMappingContext;

  @Test
  void publicCatalogAllowsAnonymousAccess() throws Exception {
    mockMvc.perform(get("/api/items/1"))
        .andExpect(status().isOk());
  }

  @Test
  void accountAndOrderPathsRequireAuthentication() throws Exception {
    mockMvc.perform(get("/api/orders/current"))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(get("/api/orders/current").with(user("member").roles("USER")))
        .andExpect(status().isOk());
  }

  @Test
  void adminNamespaceAndScatteredAdminPathsRequireAdminRole() throws Exception {
    mockMvc.perform(get("/api/admin/status").with(user("member").roles("USER")))
        .andExpect(status().isForbidden());

    mockMvc.perform(get("/api/admin/status").with(user("admin").roles("ADMIN")))
        .andExpect(status().isOk());

    mockMvc.perform(get("/orders").with(user("member").roles("USER")))
        .andExpect(status().isForbidden());

    mockMvc.perform(get("/orders").with(user("admin").roles("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void mutationRequiresCsrfToken() throws Exception {
    mockMvc.perform(post("/qna").with(user("member").roles("USER")))
        .andExpect(status().isForbidden());

    CsrfCredentials csrf = csrfCredentials();

    mockMvc.perform(post("/qna")
            .with(user("member").roles("USER"))
            .cookie(csrf.cookie())
            .header("X-XSRF-TOKEN", csrf.token()))
        .andExpect(status().isOk());
  }

  @Test
  void csrfEndpointInitializesReadableCookie() throws Exception {
    mockMvc.perform(get("/auth/csrf"))
        .andExpect(status().isOk())
        .andExpect(cookie().exists("XSRF-TOKEN"))
        .andExpect(jsonPath("$.token").isNotEmpty())
        .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"));
  }

  @Test
  void loadResponseExcludesPasswordAndIncludesRole() throws Exception {
    Member member = member("member", "encoded-password", Role.ROLE_USER);
    UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities());

    mockMvc.perform(get("/auth/load").with(authentication(authentication)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.role").value("ROLE_USER"));
  }

  @Test
  void loginPersistsAuthenticationInSession() throws Exception {
    Member member = member("member", "encoded-password", Role.ROLE_USER);
    UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(member, null, member.getAuthorities());
    when(memberService.login("member", "correct-password")).thenReturn(authentication);

    CsrfCredentials csrf = csrfCredentials();

    MvcResult loginResult = mockMvc.perform(post("/auth/login")
            .cookie(csrf.cookie())
            .header("X-XSRF-TOKEN", csrf.token())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"username":"member","password":"correct-password"}
                """))
        .andExpect(status().isOk())
        .andReturn();

    mockMvc.perform(get("/auth/load").session(
            (org.springframework.mock.web.MockHttpSession) loginResult.getRequest().getSession(false)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.role").value("ROLE_USER"));
  }

  @Test
  void updateResponseUsesSafeMemberDto() throws Exception {
    Member current = member("member", "old-password", Role.ROLE_USER);
    Member updated = member("member", "new-password", Role.ROLE_USER);
    UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(current, null, current.getAuthorities());
    when(memberService.update(eq(1L), any())).thenReturn(updated);
    CsrfCredentials csrf = csrfCredentials();

    mockMvc.perform(put("/auth/update")
            .with(authentication(authentication))
            .cookie(csrf.cookie())
            .header("X-XSRF-TOKEN", csrf.token())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "name": "Updated",
                  "gender": "FEMALE",
                  "birth": "2000-01-01",
                  "phone": "01012345678",
                  "agreeAd": false
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.role").value("ROLE_USER"));
  }

  @Test
  void corsAllowsOnlyConfiguredOriginsAndHeaders() throws Exception {
    mockMvc.perform(options("/api/items/1")
            .header("Origin", "http://localhost:5173")
            .header("Access-Control-Request-Method", "GET")
            .header("Access-Control-Request-Headers", "X-XSRF-TOKEN"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
        .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
        .andExpect(header().string("Access-Control-Allow-Headers", containsString("X-XSRF-TOKEN")));

    mockMvc.perform(options("/api/items/1")
            .header("Origin", "https://untrusted.example")
            .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isForbidden());
  }

  @Test
  void loginThrottleReturnsTooManyRequests() throws Exception {
    when(memberService.login(anyString(), anyString()))
        .thenThrow(new IllegalArgumentException("Invalid credentials"));
    CsrfCredentials csrf = csrfCredentials();

    performLogin(csrf, "192.0.2.10", null, " Member ")
        .andExpect(status().isUnauthorized());
    performLogin(csrf, "192.0.2.10", null, "member")
        .andExpect(status().isUnauthorized());
    performLogin(csrf, "192.0.2.10", null, "MEMBER")
        .andExpect(status().isTooManyRequests())
        .andExpect(header().exists("Retry-After"))
        .andExpect(jsonPath("$.error").value("Too many requests"));

    performLogin(csrf, "192.0.2.10", null, "other-member")
        .andExpect(status().isUnauthorized());
  }

  @Test
  void trustedProxySeparatesForwardedClients() throws Exception {
    when(memberService.login(anyString(), anyString()))
        .thenThrow(new IllegalArgumentException("Invalid credentials"));
    CsrfCredentials csrf = csrfCredentials();

    performLogin(csrf, "172.30.0.10", "198.51.100.10", "proxy-member")
        .andExpect(status().isUnauthorized());
    performLogin(csrf, "172.30.0.10", "198.51.100.10", "proxy-member")
        .andExpect(status().isUnauthorized());

    performLogin(csrf, "172.30.0.10", "198.51.100.11", "proxy-member")
        .andExpect(status().isUnauthorized());

    performLogin(csrf, "172.30.0.10", "198.51.100.10", "proxy-member")
        .andExpect(status().isTooManyRequests());
  }

  @Test
  void untrustedClientCannotSpoofForwardedAddress() throws Exception {
    when(memberService.login(anyString(), anyString()))
        .thenThrow(new IllegalArgumentException("Invalid credentials"));
    CsrfCredentials csrf = csrfCredentials();

    performLogin(csrf, "198.51.100.20", "203.0.113.10", "spoof-member")
        .andExpect(status().isUnauthorized());
    performLogin(csrf, "198.51.100.20", "203.0.113.11", "spoof-member")
        .andExpect(status().isUnauthorized());
    performLogin(csrf, "198.51.100.20", "203.0.113.12", "spoof-member")
        .andExpect(status().isTooManyRequests());
  }

  @Test
  void emailVerificationEndpointsAreThrottled() throws Exception {
    CsrfCredentials csrf = csrfCredentials();
    String[] emailVariants = {" Member@Example.Test ", "member@example.test"};

    for (int attempt = 0; attempt < 2; attempt++) {
      mockMvc.perform(post("/auth/send-email")
              .cookie(csrf.cookie())
              .header("X-XSRF-TOKEN", csrf.token())
              .with(request -> {
                request.setRemoteAddr("192.0.2.20");
                return request;
              })
              .contentType(MediaType.APPLICATION_JSON)
              .content("{\"email\":\"%s\"}".formatted(emailVariants[attempt])))
          .andExpect(status().isOk());
    }

    mockMvc.perform(post("/auth/send-email")
            .cookie(csrf.cookie())
            .header("X-XSRF-TOKEN", csrf.token())
            .with(request -> {
              request.setRemoteAddr("192.0.2.20");
              return request;
            })
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"MEMBER@EXAMPLE.TEST"}
                """))
        .andExpect(status().isTooManyRequests());

    mockMvc.perform(post("/auth/send-email")
            .cookie(csrf.cookie())
            .header("X-XSRF-TOKEN", csrf.token())
            .with(request -> {
              request.setRemoteAddr("192.0.2.20");
              return request;
            })
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"other@example.test"}
                """))
        .andExpect(status().isOk());

    doThrow(new RuntimeException("Invalid code"))
        .when(verificationService).verifyCode(anyString(), anyString());

    for (int attempt = 0; attempt < 2; attempt++) {
      mockMvc.perform(post("/auth/verify-code")
              .cookie(csrf.cookie())
              .header("X-XSRF-TOKEN", csrf.token())
              .with(request -> {
                request.setRemoteAddr("192.0.2.30");
                return request;
              })
              .contentType(MediaType.APPLICATION_JSON)
              .content("""
                  {"email":"member@example.test","code":"000000"}
                  """))
          .andExpect(status().isBadRequest());
    }

    mockMvc.perform(post("/auth/verify-code")
            .cookie(csrf.cookie())
            .header("X-XSRF-TOKEN", csrf.token())
            .with(request -> {
              request.setRemoteAddr("192.0.2.30");
              return request;
            })
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"member@example.test","code":"000000"}
                """))
        .andExpect(status().isTooManyRequests());
  }

  private ResultActions performLogin(
      CsrfCredentials csrf,
      String remoteAddress,
      String forwardedAddress,
      String username
  ) throws Exception {
    var requestBuilder = post("/auth/login")
        .cookie(csrf.cookie())
        .header("X-XSRF-TOKEN", csrf.token())
        .with(request -> {
          request.setRemoteAddr(remoteAddress);
          return request;
        })
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"username\":\"%s\",\"password\":\"wrong\"}".formatted(username));
    if (forwardedAddress != null) {
      requestBuilder.header("X-Forwarded-For", forwardedAddress);
    }
    return mockMvc.perform(requestBuilder);
  }

  private CsrfCredentials csrfCredentials() throws Exception {
    MvcResult result = mockMvc.perform(get("/auth/csrf"))
        .andExpect(status().isOk())
        .andReturn();
    String token = objectMapper.readTree(result.getResponse().getContentAsString())
        .get("token")
        .asText();
    Cookie cookie = MockCookie.parse(result.getResponse().getHeader(HttpHeaders.SET_COOKIE));
    return new CsrfCredentials(cookie, token);
  }

  private Member member(String username, String password, Role role) {
    return Member.builder()
        .id(1L)
        .username(username)
        .password(password)
        .name("Member")
        .age(26)
        .gender(Gender.FEMALE)
        .email("member@example.test")
        .phone(new Phone("01012345678"))
        .birth(LocalDate.of(2000, 1, 1))
        .role(role)
        .build();
  }

  private record CsrfCredentials(Cookie cookie, String token) {
  }
}
