package com.example.final_project.domain;

import java.util.Locale;

public enum Gender {
  MALE,
  FEMALE;

  public static int toInt(String gender) {
    if (gender == null || gender.isBlank()) {
      throw new IllegalArgumentException("성별 문자열이 비어있거나 null입니다.");
    }

    return switch (gender.trim().toUpperCase(Locale.ROOT)) {
      case "M", "MALE", "남자" -> 1;
      case "F", "FEMALE", "여자" -> 2;
      default -> throw new IllegalArgumentException("지원하지 않는 성별 문자열입니다: " + gender);
    };
  }

  public static Gender from(int value) {
    if (value <= 0) return null;

    return switch (value % 2) {
      case 1 -> MALE;
      case 0 -> FEMALE;
      default -> throw new IllegalArgumentException("지원하지 않는 성별 값입니다: " + value);
    };
  }

  // 🔹 enum -> int 변환용
  public int toInt() {
    return this == MALE ? 1 : 2;
  }
}
