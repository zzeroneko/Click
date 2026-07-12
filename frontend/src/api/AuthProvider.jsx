import { useState, useMemo, useEffect, useCallback } from "react";
import { AuthContext } from "../Contexts";
import { authApi, initializeCsrf } from "./Api";
import { confirm, error, success, warning } from "../util/alertUtil";
import useNav from "../hook/useNav";

const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const { goMain, goLast } = useNav();

  const handleError = useCallback(
    (err, fallback = "에러 발생", shouldThrow = true) => {
      const response = err?.response?.data;
      const message =
        typeof response === "string" ? response : response?.error || fallback;
      console.error(message, err);
      if (shouldThrow) throw new Error(message);
      return message;
    },
    []
  );

  const fetchUser = useCallback(async () => {
    setLoading(true);
    try {
      await initializeCsrf();
      const res = await authApi.get("/load");
      setUser(res.data);
    } catch (err) {
      setUser(null);
      if (err?.response?.status !== 401) {
        console.error("사용자 인증 상태를 불러오지 못했습니다.", err);
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchUser();
  }, [fetchUser]);

  const login = useCallback(
    async (credentials) => {
      try {
        await authApi.post("/login", credentials);
        await fetchUser();
        goLast();
      } catch (err) {
        handleError(err, "로그인 실패");
      }
    },
    [fetchUser, goLast, handleError]
  );

  const logout = useCallback(async () => {
    try {
      await authApi.post("/logout");
    } catch (err) {
      handleError(err, "로그아웃 실패", false);
    } finally {
      setUser(null);
    }
  }, [handleError]);

  const register = useCallback(
    async (userData) => {
      try {
        await authApi.post("/signup", userData);
        await fetchUser();
      } catch (err) {
        handleError(err, "회원가입 실패");
      }
    },
    [fetchUser, handleError]
  );

  const checkUsername = useCallback(async (username) => {
    try {
      const res = await authApi.get("/check-username", {
        params: { username },
      });
      return res.data;
    } catch (err) {
      warning("중복 확인 실패: " + (err?.response?.data || err.message));
      return false;
    }
  }, []);

  const update = useCallback(
    async (data) => {
      try {
        const res = await authApi.put("/update", data);
        setUser(res.data);
        return res;
      } catch (err) {
        handleError(err, "회원정보 수정 실패");
      }
    },
    [handleError]
  );

  const withdraw = useCallback(async () => {
    try {
      const result = await confirm(
        "정말로 회원 탈퇴하시겠습니까?",
        "탈퇴 후에는 계정을 복구할 수 없습니다."
      );

      if (!result.isConfirmed) return;

      await authApi.delete("/withdraw");
      await success("회원 탈퇴 완료", "정상적으로 탈퇴 처리되었습니다.");

      await logout();
      goMain();
    } catch (err) {
      error("회원 탈퇴 실패", "서버와의 통신 중 문제가 발생했습니다.");
      handleError(err, "회원 탈퇴 실패");
    }
  }, [logout, goMain, handleError]);

  const sendVerificationCode = useCallback(
    async (email) => {
      try {
        await authApi.post("/send-email", { email });
        return true;
      } catch (err) {
        handleError(err, "인증 코드 전송 실패");
        return false;
      }
    },
    [handleError]
  );

  const verifyEmailCode = useCallback(
    async ({ email, code }) => {
      try {
        await authApi.post("/verify-code", { email, code });
        return true;
      } catch (err) {
        handleError(err, "이메일 인증 실패");
        return false;
      }
    },
    [handleError]
  );

  const openPDF = useCallback(
    async (type) => {
      try {
        const res = await authApi.get(`/docs/${type}`, {
          responseType: "blob",
        });
        const blob = new Blob([res.data], { type: "application/pdf" });
        const url = URL.createObjectURL(blob);
        window.open(url);
      } catch (err) {
        handleError(err, "PDF 열기 실패");
      }
    },
    [handleError]
  );

  const isAuthenticated = user !== null;
  const isAdmin = user?.role === "ROLE_ADMIN";

  const value = useMemo(
    () => ({
      user,
      loading,
      isAuthenticated,
      isAdmin,
      fetchUser,
      login,
      logout,
      register,
      checkUsername,
      update,
      withdraw,
      sendVerificationCode,
      verifyEmailCode,
      openPDF,
    }),
    [
      user,
      loading,
      isAuthenticated,
      isAdmin,
      fetchUser,
      login,
      logout,
      register,
      checkUsername,
      update,
      withdraw,
      sendVerificationCode,
      verifyEmailCode,
      openPDF,
    ]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export default AuthProvider;
