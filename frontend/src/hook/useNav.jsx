import { useCallback } from "react";
import { useNavigate } from "react-router-dom";
import { useLast } from "./useContexts";

// 이 훅을 호출하면 두 개의 함수가 제공됨
const useNav = () => {
  const navigate = useNavigate();
  const last = useLast();

  const go = useCallback((...args) => {
    const [path, options] = args;
    navigate(path, options);
  }, [navigate]);

  const goLast = useCallback(() => {
    navigate(last?.pathname || "/");
  }, [last?.pathname, navigate]);

  // 브라우저 히스토리가 있으면 실제 뒤로가기, 없으면 마지막 페이지 또는 메인으로
  const goBack = useCallback(() => {
    if (window.history.length > 1) {
      navigate(-1);
    } else {
      navigate(last?.pathname || "/");
    }
  }, [last?.pathname, navigate]);

  const goMain = useCallback(() => {
    navigate("/");
  }, [navigate]);

  return { go, goLast, goBack, goMain };
};

export default useNav;
