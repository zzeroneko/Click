import styles from "../../assets/style-sheet/MyPage.module.css";
import { warning } from "../../util/alertUtil";
import AddressForm from "./AddressForm";
import Postcode from "./Postcode";

const AddressModal = ({ mode, address, onClose, onSave }) => {
  const isEdit = mode === "edit";
  const isAdd = mode === "add";

  const { form, setForm, handleChange, getTrimmedForm } = AddressForm(address);
  const { handleAddressSearch } = Postcode(setForm);

  const handleSave = () => {
    const { name, addressNo, baseAddress, detail } = getTrimmedForm();

    if (!name) return warning("입력 오류", "별명을 입력해주세요.");
    if (!addressNo || !baseAddress || !detail) {
      return warning("입력 오류", "주소와 상세주소를 모두 입력해주세요.");
    }

    const newAddress = {
      id: address?.id,
      name,
      main: address?.main ?? false,
      addressNo,
      baseAddress,
      detail,
    };

    onSave(newAddress);
    onClose();
  };

  return (
    <div className={styles.backdrop}>
      <div className={styles.modal}>
        <h2 className={styles.title}>
          {isAdd ? "주소 추가" : isEdit ? "주소 수정" : "별명 수정"}
        </h2>

        <label className={styles.label}>
          별명
          <input
            type="text"
            name="name"
            className={styles.input}
            value={form.name}
            onChange={handleChange}
            placeholder="예: 집, 회사"
          />
        </label>

        <label className={styles.label}>
          우편번호
          <input
            type="text"
            name="addressNo"
            className={styles.input}
            value={form.addressNo}
            readOnly
            onClick={handleAddressSearch}
            placeholder="예: 06236"
          />
        </label>

        <label className={styles.label}>
          주소
          <div className={styles.addressContainer}>
            <input
              type="text"
              name="baseAddress"
              className={styles.input}
              value={form.baseAddress}
              readOnly
              onClick={handleAddressSearch}
              placeholder="예: 서울시 강남구 역삼동 123-45"
            />
            <button
              type="button"
              className={styles.searchBtn}
              onClick={handleAddressSearch}
            >
              주소 찾기
            </button>
          </div>
        </label>

        <label className={styles.label}>
          상세주소
          <input
            type="text"
            name="detail"
            className={styles.input}
            value={form.detail}
            onChange={handleChange}
            placeholder="예: 3층 302호"
          />
        </label>

        <div className={styles.buttons}>
          <button className={styles.saveBtn} onClick={handleSave}>
            저장
          </button>
          <button className={styles.cancelBtn} onClick={onClose}>
            취소
          </button>
        </div>
      </div>
    </div>
  );
};

export default AddressModal;
