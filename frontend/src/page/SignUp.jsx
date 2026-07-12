import { useState, useRef, useEffect } from "react";
import PasswordField from "../component/ui/PasswordField";
import styles from "../assets/style-sheet/SignUp.module.css";
import { useAuth } from "../hook/useContexts";
import { FaChevronLeft, FaChevronRight } from "react-icons/fa6";
import { formatPhoneNumber, getError } from "../util/utils";
import { useSearchParams } from "react-router-dom";
import { error, success, warning } from "../util/alertUtil";
import useNav from "../hook/useNav";

const SignUp = () => {
  const [form, setForm] = useState({
    username: "",
    password: "",
    confirmPassword: "",
    name: "",
    email: "",
    phone: "",
    birth: "",
    gender: "",
    provider: null,
    agreePrivacy: false,
    agreeAd: false,
  });
  const [params] = useSearchParams();
  const { goBack, goMain } = useNav();
  const [socialFixedFields, setSocialFixedFields] = useState({});
  const isSocial =
    params.get("provider") !== null && params.get("provider").trim() !== "";

  const [emailState, setEmailState] = useState({
    code: "",
    verified: false,
    sent: false,
    buttonDisabled: false,
  });

  const [usernameState, setUsernameState] = useState({
    checked: false,
    clicked: false,
  });

  const [loading, setLoading] = useState(false);
  const [showHint, setShowHint] = useState(false);

  const backRef = useRef(null);

  const {
    sendVerificationCode,
    verifyEmailCode,
    login,
    register,
    checkUsername,
    openPDF,
  } = useAuth();

  const isReadOnlyField = (key) =>
    isSocial && Object.keys(socialFixedFields).includes(key);

  useEffect(() => {
    if (isSocial) {
      const socialData = {
        email: params.get("email") || "",
        provider: params.get("provider") || "",
        name: params.get("name") || "",
        phone: params.get("phone") || "",
        birth: params.get("birth") || "",
        gender: params.get("gender") || "",
      };

      const filtered = Object.fromEntries(
        Object.entries(socialData).filter(([, value]) => value.trim() !== "")
      );

      setForm((prev) => ({ ...prev, ...socialData }));
      setEmailState((prev) => ({ ...prev, verified: true }));
      setSocialFixedFields(filtered);
    }
  }, [isSocial, params]);

  const handleInputChange = ({ target: { name, value, type, checked } }) => {
    let newValue = value;
    if (type === "checkbox") newValue = checked;
    if (name === "birth") newValue = value.replace(/\D/g, "").slice(0, 6);
    if (name === "gender") newValue = value.replace(/\D/g, "").slice(0, 1);
    if (name === "phone") newValue = formatPhoneNumber(value);

    if (name === "email") {
      setEmailState({
        code: "",
        verified: false,
        sent: false,
        buttonDisabled: false,
      });
    }

    if (name === "username") {
      setUsernameState({ checked: false, clicked: false });
    }

    setForm((prev) => ({ ...prev, [name]: newValue }));
    if (name === "birth" && newValue.length === 6) backRef.current?.focus();
  };

  const handleCheck = async () => {
    const err = getError("username", form.username);
    if (err) {
      return warning("아이디 형식 불일치", err);
    }

    try {
      const available = await checkUsername(form.username);
      setUsernameState({ checked: available, clicked: true });

      if (available) {
        success("사용 가능", "이 아이디는 사용하실 수 있습니다.");
      } else {
        warning("사용 불가", "이미 사용 중인 아이디입니다.");
      }
    } catch (e) {
      console.error("아이디 중복 확인 오류:", e);
      error("오류 발생", "아이디 중복 확인 중 문제가 발생했습니다.");
    }
  };

  const handleSendCode = async () => {
    const err = getError("email", form.email);
    if (err || emailState.buttonDisabled) {
      return warning("입력 오류", err || "잠시 후 다시 시도해주세요.");
    }

    setEmailState((prev) => ({ ...prev, buttonDisabled: true }));

    setTimeout(() => {
      setEmailState((prev) => ({ ...prev, buttonDisabled: false }));
    }, 5000);

    try {
      await sendVerificationCode(form.email);
      success("코드 전송 완료", "인증 코드가 이메일로 전송되었습니다.");
      setEmailState((prev) => ({ ...prev, sent: true }));
    } catch (err) {
      const errorMsg = err?.response?.data || err.message;
      warning("코드 전송 실패", errorMsg);
    }
  };

  const handleVerifyCode = async () => {
    if (!emailState.code) {
      return warning("입력 오류", "인증 코드를 입력해주세요.");
    }

    try {
      await verifyEmailCode({ email: form.email, code: emailState.code });
      setEmailState((prev) => ({ ...prev, verified: true }));
      success("이메일 인증 완료", "정상적으로 인증되었습니다.");
    } catch (err) {
      const message = err?.response?.data || err.message;
      warning("인증 실패", "코드 인증에 실패했습니다.\n" + message);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const required = [
      "username",
      "password",
      "name",
      "birth",
      "gender",
      "phone",
      "email",
    ];

    for (const field of required) {
      if (isSocial && ["password", "birth", "gender"].includes(field)) continue;
      const err = getError(field, form[field]);
      if (err) return warning("입력 오류", err);
    }

    if (!usernameState.checked) {
      return warning("중복 확인 필요", "아이디 중복 확인을 해주세요.");
    }

    if (!isSocial && form.password !== form.confirmPassword) {
      return warning("비밀번호 오류", "비밀번호가 일치하지 않습니다.");
    }

    if (!emailState.verified) {
      return warning("이메일 인증 필요", "이메일 인증을 완료해 주세요.");
    }

    if (!form.agreePrivacy) {
      return warning("동의 필요", "개인정보 처리방침에 동의해 주세요.");
    }

    try {
      setLoading(true);
      await register({
        ...form,
        password: isSocial ? null : form.password,
        phone: form.phone.replace(/-/g, ""),
      });

      success("가입 완료", "성공적으로 회원가입이 완료되었습니다.");

      if (!isSocial) {
        await login({ username: form.username, password: form.password });
      } else {
        goMain();
      }
    } catch (err) {
      const message = err?.response?.data || err.message;
      error("회원가입 실패", message);
    } finally {
      setLoading(false);
    }
  };

  const getUsernameMessage = () => {
    if (!usernameState.clicked)
      return ["닉네임 중복 확인을 해주세요.", styles.info];
    if (usernameState.checked)
      return ["사용 가능한 닉네임입니다.", styles.success];
    return ["이미 사용 중인 닉네임입니다.", styles.error];
  };

  const [message, messageClass] = getUsernameMessage();

  return (
    <form className={styles.formContainer} onSubmit={handleSubmit}>
      <button
        type="button"
        className={styles.backButton}
        onClick={goBack}
        aria-label="뒤로 가기"
      >
        <FaChevronLeft />
        뒤로
      </button>
      <h2 className={styles.title}>회원가입</h2>
      <div className={styles.formBox}>
        <div className={styles.inputContainer}>
          <input
            name="username"
            placeholder="아이디"
            autoComplete="off"
            className={styles.input}
            value={form.username}
            onChange={handleInputChange}
            onFocus={() => setShowHint(true)}
            onBlur={() => setShowHint(false)}
          />
          {showHint && (
            <p className={styles.hint}>
              아이디는 6자 이상, 영문과 숫자만 사용할 수 있습니다.
            </p>
          )}
          <button
            type="button"
            onClick={handleCheck}
            disabled={usernameState.checked && usernameState.clicked}
          >
            중복확인
          </button>
        </div>
        {message && (
          <p className={`${styles.message} ${messageClass}`}>{message}</p>
        )}

        {!isSocial && (
          <div className={styles.Group}>
            <PasswordField
              name="password"
              value={form.password}
              onChange={handleInputChange}
              label="비밀번호"
              register
            />

            <PasswordField
              name="confirmPassword"
              value={form.confirmPassword}
              onChange={handleInputChange}
              label="비밀번호 확인"
              register
            />
          </div>
        )}

        <div className={styles.inlineFields}>
          <input
            name="name"
            placeholder="이름"
            autoComplete="off"
            className={`${styles.input} ${styles.username}`}
            value={form.name}
            onChange={handleInputChange}
            readOnly={isReadOnlyField("name")}
          />
          <div className={styles.idNo}>
            <input
              name="birth"
              inputMode="numeric"
              autoComplete="off"
              maxLength={6}
              placeholder="000000"
              value={form.birth}
              onChange={handleInputChange}
              className={styles.frontNo}
              readOnly={isReadOnlyField("birth")}
            />
            <span>&nbsp;-&nbsp;</span>
            <input
              name="gender"
              inputMode="numeric"
              autoComplete="off"
              maxLength={1}
              placeholder="0"
              value={form.gender}
              onChange={handleInputChange}
              className={styles.backNo}
              ref={backRef}
              readOnly={isReadOnlyField("gender")}
            />
            <span>&nbsp;⚹⚹⚹⚹⚹⚹</span>
          </div>
        </div>

        <input
          name="phone"
          type="phone"
          placeholder="전화번호"
          autoComplete="off"
          maxLength={13}
          className={styles.input}
          value={form.phone}
          onChange={handleInputChange}
          readOnly={isReadOnlyField("phone")}
        />
        <div className={styles.Group}>
          <div className={styles.inputContainer}>
            <input
              name="email"
              type="email"
              placeholder="이메일"
              autoComplete="off"
              className={styles.input}
              value={form.email}
              onChange={handleInputChange}
              readOnly={isReadOnlyField("email")}
            />
            <button
              type="button"
              onClick={handleSendCode}
              disabled={emailState.verified || emailState.buttonDisabled}
            >
              인증
            </button>
          </div>

          {emailState.sent && !emailState.verified && (
            <div className={styles.inputContainer}>
              <input
                type="text"
                autoComplete="off"
                placeholder="인증 코드 입력"
                className={styles.input}
                value={emailState.code}
                onChange={(e) =>
                  setEmailState((prev) => ({ ...prev, code: e.target.value }))
                }
              />
              <button type="button" onClick={handleVerifyCode}>
                확인
              </button>
            </div>
          )}
        </div>

        {/* 약관 동의 */}
        <div className={styles.agreeContainer}>
          {[
            {
              id: "agreePrivacy",
              label: "개인정보 처리방침에 동의합니다. (필수)",
              action: () => openPDF("Privacy"),
            },
            {
              id: "agreeAd",
              label: "광고성 정보 수신에 동의합니다. (선택)",
              action: () => openPDF("Marketing"),
            },
          ].map(({ id, label, action }) => (
            <div key={id}>
              <input
                type="checkbox"
                id={id}
                name={id}
                checked={form[id]}
                onChange={handleInputChange}
                className={styles.agreeCheckbox}
              />
              <label htmlFor={id} className={styles.agreeLabel}>
                {label}
              </label>
              <FaChevronRight onClick={action} />
            </div>
          ))}
        </div>

        <p className={styles.privacyText}>
          {isSocial && "정보가 모자라 추가적인 정보를 입력받습니다."}
          <br />
          회원 가입을 위해 수집하는 개인정보는 서비스 제공 및 회원 관리 목적에만
          사용됩니다.
        </p>

        <button
          type="submit"
          className={styles.submitButton}
          disabled={loading}
        >
          {loading ? "가입 중..." : "가입하기"}
        </button>
      </div>
    </form>
  );
};

export default SignUp;
