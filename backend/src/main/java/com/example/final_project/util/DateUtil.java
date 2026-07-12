package com.example.final_project.util;

import com.example.final_project.domain.Gender;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateUtil {

  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
  private static final DateTimeFormatter DATE6_FORMAT = DateTimeFormatter.ofPattern("yyMMdd");

  /**
   * ✅ LocalDate → "yyMMdd" (6자리 문자열)
   */
  public static String formatDate6(LocalDate date) {
    if (date == null) {
      throw new IllegalArgumentException("날짜가 null입니다.");
    }
    return date.format(DATE6_FORMAT);
  }

  /**
   * ✅ yyyyMMdd 형식 문자열 → LocalDate
   */
  public static LocalDate parseDate(String str) {
    return LocalDate.parse(str, DATE_FORMAT);
  }

  /**
   * ✅ 주민번호 앞자리(6자리) + 성별코드로 LocalDate 복원
   *
   * @param date   : "yyMMdd" 형식 문자열 (6자리)
   * @param gender : 1~4
   */
  public static LocalDate parseDate6(String date, int gender) {
    validateNum(date, 6, "생년월일");
    int century = (gender - 1) / 2 + 19;
    String yyyymmdd = century + date;
    return LocalDate.parse(yyyymmdd, DATE_FORMAT);
  }

  /**
   * ✅ 생년 + 생일 → 주민번호 앞 6자리 조합
   *
   * @param birthYear : "yyyy"
   * @param birthday  : "MMdd" 또는 "MM-dd" 등
   */
  public static String toSixDigitBirth(String birthYear, String birthday) {
    if (birthYear == null || birthday == null) return null;

    String sanitizedYear = birthYear.replaceAll("\\D", "");
    String sanitizedDay = birthday.replaceAll("\\D", "");

    validateNum(sanitizedYear, 4, "연도");
    validateNum(sanitizedDay, 4, "생일"); // 생일은 MMdd 4자리

    return sanitizedYear.substring(2) + sanitizedDay;
  }

  /**
   * ✅ 성별 + 연도 문자열로 성별코드 계산
   */
  public static int toGenderCode(int gender, String birthYear) {
    String sanitizedYear = birthYear.replaceAll("[^\\d]", "");
    int century = Integer.parseInt(sanitizedYear) / 100 - 19;
    return gender + century * 2;
  }

  /**
   * ✅ 성별 + 연도로 성별코드 계산
   */
  public static String toGenderCode(String gender, String birthyear) {
    String year = birthyear.substring(0, 4);
    int century = Integer.parseInt(year) / 100 - 19;
    int genderInt = Gender.toInt(gender);
    int result = genderInt + century * 2;
    return result + "";
  }

  // ✅ 출생연도(yyyy) 추출
  public static int extractFullBirthYear(String birth6, int genderCode) {
    return parseDate6(birth6, genderCode).getYear();
  }

  /**
   * ✅ 자리수 고정 숫자 검증
   */
  private static void validateNum(String value, int expectedLength, String fieldName) {
    if (!value.matches("\\d+")) {
      throw new IllegalArgumentException(fieldName + "는 숫자여야 합니다.");
    }
    if (value.length() != expectedLength) {
      throw new IllegalArgumentException(fieldName + "는 " + expectedLength + "자리여야 합니다.");
    }
  }
}
