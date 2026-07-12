package com.example.final_project.handler;

import com.example.final_project.entity.Member;
import com.example.final_project.repository.MemberRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class SocialSuccessHandler implements AuthenticationSuccessHandler {

  private final MemberRepository memberRepository;

  @Value("${frontend.url.user}")
  private String userUrl;

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request,
                                      HttpServletResponse response,
                                      Authentication authentication) throws IOException {

    if (!(authentication.getPrincipal() instanceof OAuth2User oAuth2User)) {
      throw new IllegalArgumentException("OAuth2User가 아닙니다.");
    }

    String email = String.valueOf(oAuth2User.getAttributes().get("email"));
    String provider = extractProvider(authentication);

    memberRepository.findByEmailAndProvider(email, provider)
        .ifPresentOrElse(
            member -> loginAndRedirect(response, member),
            () -> redirectToSignupWithParams(response, oAuth2User, provider)
        );
  }

  private void loginAndRedirect(HttpServletResponse response, Member member) {
    var authToken = new UsernamePasswordAuthenticationToken(
        member, null, member.getAuthorities());
    SecurityContextHolder.getContext().setAuthentication(authToken);

    sendRedirect(response, userUrl);
  }

  private void redirectToSignupWithParams(HttpServletResponse response, OAuth2User user, String provider) {
    Map<String, Object> attr = user.getAttributes();

    String redirectUrl = String.format("%s/signup?email=%s&provider=%s&name=%s&phone=%s&birth=%s&gender=%s",
        userUrl,
        encode(attr.get("email")),
        encode(provider),
        encode(attr.get("name")),
        encode(attr.get("phone")),
        encode(attr.get("birth")),
        encode(attr.get("gender"))
    );

    sendRedirect(response, redirectUrl);
  }

  private String encode(Object value) {
    return URLEncoder.encode(value != null ? value.toString() : "", StandardCharsets.UTF_8);
  }

  private void sendRedirect(HttpServletResponse response, String url) {
    try {
      response.sendRedirect(url);
    } catch (IOException e) {
      throw new IllegalStateException("리다이렉트 중 예외 발생", e);
    }
  }

  private String extractProvider(Authentication authentication) {
    if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
      return oauthToken.getAuthorizedClientRegistrationId();
    }
    throw new IllegalArgumentException("OAuth2AuthenticationToken이 아닙니다.");
  }
}
