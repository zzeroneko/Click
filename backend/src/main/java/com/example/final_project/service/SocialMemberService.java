package com.example.final_project.service;

import com.example.final_project.DTO.SocialMemberDTO;
import com.example.final_project.entity.Member;
import com.example.final_project.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import com.example.final_project.domain.Role;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocialMemberService extends DefaultOAuth2UserService {

  private final MemberRepository memberRepository;

  @Override
  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2User oAuth2User = super.loadUser(userRequest);
    String provider = userRequest.getClientRegistration().getRegistrationId();

    SocialMemberDTO userDTO = SocialMemberDTO.toDTO(provider, oAuth2User.getAttributes());

    Optional<Member> existingMember = memberRepository.findByEmailAndProvider(userDTO.getEmail(), provider);

    if (existingMember.isPresent()) {
      return existingMember.get();

    }
    return new DefaultOAuth2User(
        List.of(new SimpleGrantedAuthority(Role.ROLE_GUEST.name())),
        userDTO.toMap(),
        "email"
    );
  }
}