// 전화번호 형식 자동 정리
export const formatPhoneNumber = (value) => {
  const digits = value.replace(/\D/g, "").slice(0, 11); // 숫자만 추출, 11자리까지 허용

  const format = (...parts) => parts.filter(Boolean).join("-");

  // 패턴 분류
  const isServiceNumber = /^0(15|16|18)\d/.test(digits); // 예: 1588-0000
  const isTollFree = /^080/.test(digits);                // 예: 080-123-4567
  const isMobile = /^01[016789]/.test(digits);           // 예: 010-1234-5678
  const isVoip = /^070/.test(digits);                    // 예: 070-1234-5678
  const isSeoul = /^02/.test(digits);                    // 예: 02-123-4567
  const isAreaCode = /^0[3-6][0-9]/.test(digits);        // 예: 031-123-4567

  if (isServiceNumber && digits.length >= 8) {
    return format(digits.slice(0, 4), digits.slice(4));
  }

  if (isTollFree && digits.length >= 8) {
    return format(digits.slice(0, 3), digits.slice(3));
  }

  if (isMobile || isVoip) {
    if (digits.length < 4) return digits;
    if (digits.length < 8) return format(digits.slice(0, 3), digits.slice(3));
    return format(digits.slice(0, 3), digits.slice(3, 7), digits.slice(7));
  }

  if (isSeoul) {
    if (digits.length < 3) return digits;
    if (digits.length < 6) return format(digits.slice(0, 2), digits.slice(2));
    if (digits.length < 10)
      return format(digits.slice(0, 2), digits.slice(2, 5), digits.slice(5));
    return format(digits.slice(0, 2), digits.slice(2, 6), digits.slice(6));
  }

  if (isAreaCode) {
    if (digits.length < 4) return digits;
    if (digits.length < 7) return format(digits.slice(0, 3), digits.slice(3));
    if (digits.length < 11)
      return format(digits.slice(0, 3), digits.slice(3, 6), digits.slice(6));
    return format(digits.slice(0, 3), digits.slice(3, 7), digits.slice(7));
  }

  return digits; // 그대로 반환
};

// ISO & localdate 날짜 형식을 한국어 형식으로 변환
export const formatKoreanDate = (isoString) => {
  const date = new Date(isoString);
  if (isNaN(date)) return "비공개";

  return `${date.getFullYear()}년 ${date.getMonth() + 1}월 ${date.getDate()}일`;
};

// 성별 형식 변환
export const formatGender = (gender) => {
  if (!gender) return "비공개";
  return gender === "MALE" ? "남성" : gender === "FEMALE" ? "여성" : "비공개";
};

// 필드별 유효성 검사 및 에러 메시지 반환
export const getError = (field, value) => {
  const trimmed = value?.toString().trim();

  const isEmpty = (v) => !v || v.trim() === "";

  const checkLength = (label, min, max) => (v) =>
    v.length < min
      ? `${label}는 ${min}자 이상이어야 합니다.`
      : v.length > max
      ? `${label}는 ${max}자 이하여야 합니다.`
      : null;

  const hasInvalidSpecialChar = (v) => /[^a-zA-Z0-9!@#$%^&*]/.test(v);
  const hasAllowedSpecialChar = (v) =>
    [...v.replace(/[a-zA-Z0-9]/g, "")].some((c) => "!@#$%^&*".includes(c));
  const isPasswordComboValid = (v) => {
    const hasLetter = /[a-zA-Z]/.test(v);
    const hasNumber = /[0-9]/.test(v);
    const hasSpecial = hasAllowedSpecialChar(v);
    return [hasLetter, hasNumber, hasSpecial].filter(Boolean).length >= 2;
  };

  if (isEmpty(trimmed)) {
    const messages = {
      username: "아이디를 입력해주세요.",
      password: "비밀번호를 입력해주세요.",
      email: "이메일을 입력해주세요.",
      phone: "전화번호를 입력해주세요.",
      birth: "주민번호 앞 6자리를 입력해주세요.",
      gender: "성별 코드를 입력해주세요.",
      name: "이름을 입력해주세요.",
    };
    return messages[field] ?? null;
  }

  switch (field) {
    case "username": {
      const v = trimmed.toLowerCase();
      if (v === "admin") return "해당 아이디는 사용할 수 없습니다.";

      const lengthError = checkLength("아이디", 6, 50)(v);
      if (lengthError) return lengthError;

      if (!/^[a-z0-9]+$/.test(v)) {
        return "아이디는 영문 소문자와 숫자만 사용할 수 있습니다.";
      }
      break;
    }

    case "password": {
      const v = trimmed;

      const lengthError = checkLength("비밀번호", 8, 100)(v);
      if (lengthError) return lengthError;

      if (hasInvalidSpecialChar(v)) {
        return "비밀번호에 허용되지 않은 특수문자가 포함되어 있습니다.";
      }

      if (!isPasswordComboValid(v)) {
        return "비밀번호는 영문, 숫자, 특수문자 중 2가지 이상 조합이어야 합니다.";
      }
      break;
    }

    case "email": {
      const v = trimmed;
      const emailRegex = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
      if (!emailRegex.test(v)) return "유효한 이메일 형식이 아닙니다.";
      break;
    }

    case "phone": {
      const digits = trimmed.replace(/\D/g, "");
      if (digits.length < 10 || digits.length > 11) {
        return "전화번호는 10~11자리 숫자여야 합니다.";
      }
      break;
    }

    case "birth":
      if (!/^\d{6}$/.test(trimmed)) {
        return "형식이 잘못되었습니다. 예: 970101";
      }
      break;

    case "gender":
      if (!/^[1-4]$/.test(trimmed)) {
        return "성별 코드는 1~4 중 하나여야 합니다.";
      }
      break;
  }

  return null;
};