import { useState } from "react";
import { FiEye, FiEyeOff } from "react-icons/fi";
import styles from "../../assets/style-sheet/PasswordField.module.css";

const PasswordField = ({ name, value, onChange, label, register }) => {
  const [showPassword, setShowPassword] = useState(false);

  const getAutoComplete = () => {
    if (name === "password") return "new-password";
    if (name === "confirmPassword") return "new-password";
    return "off";
  };

  return (
    <div
      className={`${styles.inputWrapper} ${register ? styles.register : ""}`}
    >
      <input
        type={showPassword ? "text" : "password"}
        name={name}
        value={value}
        onChange={onChange}
        placeholder={label || "비밀번호"}
        autoComplete={getAutoComplete()}
        className={`${styles.input} ${register ? styles.register : ""}`}
      />
      <button
        type="button"
        onClick={() => setShowPassword((prev) => !prev)}
        className={styles.toggleButton}
        aria-label={showPassword ? "비밀번호 숨기기" : "비밀번호 보기"}
      >
        {showPassword ? <FiEyeOff /> : <FiEye />}
      </button>
    </div>
  );
};

export default PasswordField;
