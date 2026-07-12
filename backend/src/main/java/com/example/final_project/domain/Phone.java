package com.example.final_project.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

import java.util.Objects;

@Getter
@Embeddable
public class Phone {

  // 원본 번호 반환 (하이픈 없는 숫자 형태)
  @Column(length = 15)
  private String phone;  // 예: 01012345678

  protected Phone() {
  }

  public Phone(String phone) {
    this.phone = normalizeNumber(phone);
  }

  // 하이픈 제거: "010-1234-5678" → "01012345678"
  private String normalizeNumber(String number) {
    return number.replaceAll("[^0-9]", "");  // 숫자만 남김
  }

  // 포맷된 번호: 010-1234-5678
  public String format() {
    if (phone == null || phone.length() != 11) return phone;

    String first = phone.substring(0, 3);  // 010
    String mid = phone.substring(3, 7);    // 1234
    String last = phone.substring(7);      // 5678
    return first + "-" + mid + "-" + last;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Phone num)) return false;
    return Objects.equals(phone, num.phone);
  }

  @Override
  public int hashCode() {
    return Objects.hash(phone);
  }

  @Override
  public String toString() {
    return format();  // 보기 좋은 형태로 출력
  }
}