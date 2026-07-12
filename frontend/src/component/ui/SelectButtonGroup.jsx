import { useEffect, useRef, useState } from "react";
import styles from "../../assets/style-sheet/Button.module.css";

const SelectButtonGroup = ({ options = [], selected, onChange }) => {
  const [dropItem, setDropItem] = useState(false);
  const groupRef = useRef(null);

  const changeBtn = (label) => {
    if (label === "가격순") {
      // 토글 처리
      setDropItem((prev) => !prev);
    } else {
      onChange(label, ["인기순", "최신순", "가격순"]);
      setDropItem(false);
    }
  };

  const changeLabel = (price) => {
    const name = price === "cheep" ? "낮은 가격" : "높은 가격";
    onChange(name, ["인기순", "최신순", name]);
    setDropItem(false);
  };

  // 바깥 클릭 시 드롭다운 닫기
  useEffect(() => {
    const handleClickOutside = (e) => {
      if (groupRef.current && !groupRef.current.contains(e.target)) {
        setDropItem(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  return (
    <div className={styles.flexBox} ref={groupRef}>
      {options.map((label) => {
        const isPriceRelated =
          label === "가격순" || label === "낮은 가격" || label === "높은 가격";

        if (dropItem && isPriceRelated) {
          return (
            <div key={label} className={styles.btnGroup}>
              <button disabled type="button" className={`${styles.btn} ${styles.module}`} onClick={() => setDropItem(false)}>
                가격순
              </button>
              <button
                type="button"
                className={`${styles.btn} ${styles.module} ${styles.cheep} `}
                onClick={() => changeLabel("cheep")}
              >
                낮은 가격
              </button>
              <button
                type="button"
                className={`${styles.btn} ${styles.module} ${styles.expensive}`}
                onClick={() => changeLabel("expensive")}
              >
                높은 가격
              </button>
            </div>
          );
        } else {
          return (
            <button
              key={label}
              className={`${styles.module} ${selected === label ? styles.choice : ""}`}
              onClick={() => changeBtn(label)}
            >
              {label}
            </button>
          );
        }
      })}
    </div>
  );
};

export default SelectButtonGroup;
