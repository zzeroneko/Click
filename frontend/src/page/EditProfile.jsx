import { useState, useEffect, useRef } from "react";
import { useAuth } from "../hook/useContexts";
import styles from "../assets/style-sheet/Edit.module.css";
import DateInput from "../component/ui/DatePicker";
import { FaAngleDown } from "react-icons/fa";
import { formatPhoneNumber } from "../util/utils";
import { alert, error } from "../util/alertUtil";
import useNav from "../hook/useNav";

const EditProfile = () => {
  const { user, update } = useAuth();
  const { go } = useNav();
  const genderRef = useRef(null);
  const [genderOpen, setGenderOpen] = useState(false);

  const [form, setForm] = useState({
    name: "",
    gender: null,
    birth: "",
    phone: "",
    agreeAd: false,
  });

  // 초기값 세팅
  useEffect(() => {
    if (user) {
      setForm({
        name: user.name || "",
        gender: user.gender || null,
        birth: user.birth || "",
        phone: user.phone || "",
        agreeAd: user.agreeAd ?? false,
      });
    }
  }, [user]);

  // 성별 선택창 외부 클릭 시 닫기
  useEffect(() => {
    const handleClickOutside = (e) => {
      if (genderRef.current && !genderRef.current.contains(e.target)) {
        setGenderOpen(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  // 입력 핸들러
  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;

    if (name === "phone") {
      const formatted = formatPhoneNumber(value);
      setForm((prev) => ({ ...prev, phone: formatted }));
    } else if (type === "checkbox") {
      setForm((prev) => ({ ...prev, [name]: checked }));
    } else {
      setForm((prev) => ({ ...prev, [name]: value }));
    }
  };

  const handleGenderSelect = (selectedGender) => {
    setForm((prev) => ({ ...prev, gender: selectedGender }));
    setGenderOpen(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await update(form);
      await alert("수정 완료", "정보가 성공적으로 수정되었습니다.");
      go("/mypage/profile", { replace: true });
    } catch (err) {
      console.error(err);
      error("수정 실패", err?.response?.data || err.message);
    }
  };
  return (
    <form onSubmit={handleSubmit} className={styles.formContainer}>
      <h2 className={styles.title}>정보 수정</h2>

      <div className={styles.content}>
        <label>
          <span className={styles.label}>이름:</span>
          <input
            name="name"
            value={form.name}
            onChange={handleChange}
            required
            className={styles.input}
          />
        </label>
      </div>
      <div className={styles.content}>
        <label className={styles.selectcontain}>
          <span className={styles.label}>성별:</span>
          <div
            ref={genderRef}
            className={`${styles.select} ${genderOpen ? styles.active : ""}`}
          >
            <button
              type="button"
              className={`${styles.input} ${styles.btn}`}
              onClick={() => setGenderOpen((prev) => !prev)}
            >
              {form.gender === "MALE"
                ? "남성"
                : form.gender === "FEMALE"
                ? "여성"
                : "비공개"}
            </button>
            <FaAngleDown className={styles.arrow} />
            {genderOpen && (
              <ul className={styles.optionList}>
                <li
                  className={styles.option}
                  onClick={() => handleGenderSelect(null)}
                >
                  비공개
                </li>
                <li
                  className={styles.option}
                  onClick={() => handleGenderSelect("MALE")}
                >
                  남성
                </li>
                <li
                  className={styles.option}
                  onClick={() => handleGenderSelect("FEMALE")}
                >
                  여성
                </li>
              </ul>
            )}
          </div>
        </label>
      </div>

      <div className={styles.content}>
        <label>
          <span className={styles.label}>생일:</span>
          <DateInput
            name="birth"
            value={form.birth}
            onChange={handleChange}
            className={`${styles.input} ${styles.dateinput}`}
          />
        </label>
      </div>

      <div className={styles.content}>
        <label>
          <div className={`${styles.label} ${styles.div}`}>전화번호</div>
          <input
            name="phone"
            value={form.phone}
            onChange={handleChange}
            className={styles.input}
            placeholder="010-0000-0000"
            maxLength={13}
          />
        </label>
      </div>
      <div className={styles.content}>
        <label>
          <span className={styles.label}>광고 수신 동의:</span>
          <input
            type="checkbox"
            name="agreeAd"
            onChange={handleChange}
            checked={form.agreeAd}
            className={styles.agreeCheckbox}
          />
        </label>
      </div>

      <button type="submit" className={styles.editButton}>
        수정 완료
      </button>
    </form>
  );
};

export default EditProfile;
