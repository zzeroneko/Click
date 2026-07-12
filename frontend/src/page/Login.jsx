import { useEffect, useState } from "react";
import styles from "../assets/style-sheet/Login.module.css";
import PasswordField from "../component/ui/PasswordField";
import { useAuth } from "../hook/useContexts";
import { GoogleIcon, KakaoIcon, NaverIcon } from "../component/ui/Icon";
import { FaChevronLeft } from "react-icons/fa6";
import { error, warning } from "../util/alertUtil";
import useNav from "../hook/useNav";

const back_url = import.meta.env.VITE_BACKEND_URL;
const oauth2_uri = import.meta.env.VITE_OAUTH2_URI;

const Login = () => {
  const { go, goBack } = useNav();
  const { login, fetchUser } = useAuth();

  const [form, setForm] = useState({ username: "", password: "" });

  useEffect(() => {
  if (location.pathname !== "/login") {
    fetchUser();
  }
}, [fetchUser]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  function validateForm() {
    if (!form.username) {
      warning("아이디 누락", "아이디를 입력해주세요.");
      return false;
    }
    if (!form.password) {
      warning("비밀번호 누락", "비밀번호를 입력해주세요.");
      return false;
    }
    return true;
  }

  const handleLogin = async (e) => {
    e.preventDefault();
    if (!validateForm()) return;

    try {
      await login({ username: form.username, password: form.password });
    } catch (err) {
      const message =
        err?.response?.data || err.message || "로그인 중 오류가 발생했습니다.";
      error("로그인 실패", message);
    }
  };

  const startSocialLogin = (provider) => {
    window.location.href = `${back_url}${oauth2_uri}${provider}`;
  };

  return (
    <div className={styles.container}>
      <button
        type="button"
        className={styles.backButton}
        onClick={goBack}
        aria-label="뒤로 가기"
      >
        <FaChevronLeft />
        뒤로
      </button>
      <h2 className={styles.title}>로그인</h2>

      {/* 일반 로그인 */}
      <form onSubmit={handleLogin}>
        <input
          type="text"
          name="username"
          placeholder="아이디"
          autoComplete="username"
          value={form.username}
          onChange={handleChange}
          className={styles.formInput}
        />
        <PasswordField
          name="password"
          value={form.password}
          onChange={handleChange}
          label="비밀번호"
          register={false}
        />
        <button type="submit" className={styles.loginButton}>
          로그인
        </button>
        <button
          type="button"
          className={styles.signupButton}
          onClick={() => go("/signup")}
        >
          회원 가입
        </button>
      </form>

      <hr className={styles.hr} />
      <p className={styles.socialLoginText}>또는 소셜 로그인</p>

      {/* 소셜 로그인 */}
      <div className={styles.socialLoginContainer}>
        <button
          onClick={() => startSocialLogin("google")}
          className={`${styles.google} ${styles.socialLoginButton}`}
        >
          <GoogleIcon />
          <span className={styles.socialLoginText}>Google로 로그인</span>
        </button>
        <button
          onClick={() => startSocialLogin("naver")}
          className={`${styles.naver} ${styles.socialLoginButton}`}
        >
          <NaverIcon />
          <span className={`${styles.socialLoginText}`}>네이버로 로그인</span>
        </button>
        <button
          onClick={() => startSocialLogin("kakao")}
          className={`${styles.kakao} ${styles.socialLoginButton}`}
        >
          <KakaoIcon />
          <span className={`${styles.socialLoginText}`}>카카오 로그인</span>
        </button>
      </div>
    </div>
  );
};

export default Login;
