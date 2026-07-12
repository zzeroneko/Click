import Swal from "sweetalert2";

const BRAND = "#d1907f";
const BRAND_HOVER = "#c4806e";

const base = {
  confirmButtonColor: BRAND,
  cancelButtonColor: "#888",
  confirmButtonText: "확인",
  customClass: {
    popup: "swal-mobile-popup",
    confirmButton: "swal-confirm-btn",
  },
};

// 기본 알림
export const alert = (title, text = "", icon = "info") => {
  return Swal.fire({ ...base, title, text, icon });
};

// 성공 알림
export const success = (title, text = "") => {
  return Swal.fire({ ...base, title, text, icon: "success" });
};

// 에러 알림
export const error = (title, text = "") => {
  return Swal.fire({ ...base, title, text, icon: "error" });
};

// 경고 알림
export const warning = (title, text = "") => {
  return Swal.fire({ ...base, title, text, icon: "warning" });
};

// 사용자 확인 (확인/취소)
export const confirm = (
  title,
  text = "",
  confirmText = "확인",
  cancelText = "취소"
) => {
  return Swal.fire({
    ...base,
    title,
    text,
    icon: "question",
    showCancelButton: true,
    confirmButtonText: confirmText,
    cancelButtonText: cancelText,
  });
};
