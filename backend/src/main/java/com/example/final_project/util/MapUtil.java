package com.example.final_project.util;

import com.example.final_project.DTO.SocialMemberDTO;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MapUtil {

  public static Optional<Map<String, Object>> getMap(Map<String, Object> map, String key) {
    Object value = map.get(key);
    if (value instanceof Map<?, ?> rawMap) {
      Map<String, Object> result = new HashMap<>();
      for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
        if (entry.getKey() instanceof String strKey) {
          result.put(strKey, entry.getValue());
        } else {
          return Optional.empty(); // 키가 String이 아니면 실패
        }
      }
      return Optional.of(result);
    }
    return Optional.empty();
  }

  public static void putIfNotNull(Map<String, Object> map, String key, Object value) {
    if (key != null && value != null) {
      map.put(key, value);
    }
  }

  public static String getString(Map<String, Object> map, String key) {
    Object value = map.get(key);
    return (value instanceof String str) ? str : null;
  }

  public static String resolvePath(Map<String, Object> map, String keyPath) {
    String[] keys = keyPath.split("\\.");
    Map<String, Object> current = map;

    for (int i = 0; i < keys.length - 1; i++) {
      current = getMap(current, keys[i]).orElse(null);
      if (current == null) return null;
    }
    return getString(current, keys[keys.length - 1]);
  }

  public static SocialMemberDTO parseSocialMember(String provider, Map<String, Object> attributes) {
    return switch (provider) {
      case "google" -> parseBasic(provider, attributes, "name", "email");
      case "kakao" -> parseBasic(provider, attributes, "properties.nickname", "kakao_account.email");
      case "naver" -> parseNaver(provider, attributes);
      default -> throw new IllegalArgumentException("지원하지 않는 provider: " + provider);
    };
  }

  private static SocialMemberDTO parseBasic(String provider, Map<String, Object> attrs, String namePath, String emailPath) {
    return SocialMemberDTO.builder()
        .name(resolvePath(attrs, namePath))
        .email(resolvePath(attrs, emailPath))
        .provider(provider)
        .build();
  }

  private static SocialMemberDTO parseNaver(String provider, Map<String, Object> attrs) {
    String prefix = "response";
    return SocialMemberDTO.builder()
        .name(resolvePath(attrs, prefix + ".name"))
        .email(resolvePath(attrs, prefix + ".email"))
        .phone(resolvePath(attrs, prefix + ".mobile"))
        .birth(DateUtil.toSixDigitBirth(
            resolvePath(attrs, prefix + ".birthyear"),
            resolvePath(attrs, prefix + ".birthday")))
        .gender(DateUtil.toGenderCode(
            resolvePath(attrs, prefix + ".gender"),
            resolvePath(attrs, prefix + ".birthyear")))
        .provider(provider)
        .build();
  }
}
