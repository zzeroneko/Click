import { useAuth, useAddress } from "../hook/useContexts";
import { useEffect, useState } from "react";
import { BsCaretUpFill } from "react-icons/bs";
import { TbSettings, TbSettingsPlus } from "react-icons/tb";
import { formatGender, formatKoreanDate } from "../util/utils";
import AddressModal from "../component/ui/AddressModal";
import styles from "../assets/style-sheet/MyPage.module.css";
import { FiEdit2 } from "react-icons/fi";
import { error } from "../util/alertUtil";
import useNav from "../hook/useNav";

const MyPage = () => {
  const { user, fetchUser, logout, withdraw } = useAuth();
  const {
    addressList,
    mainId,
    addAddress,
    updateAddress,
    deleteAddress,
    setMain,
    loading,
  } = useAddress();
  const { go, goMain } = useNav();
  const [editingAddress, setEditingAddress] = useState(null);
  const [showInfo, setShowInfo] = useState(true);
  const [showAddress, setShowAddress] = useState(false);
  const [showLogin, setShowLogin] = useState(false);

  useEffect(() => {
    (async () => {
      try {
        await fetchUser();
        console.log("유저 정보 갱신 완료");
      } catch (e) {
        console.error("유저 정보 갱신 실패", e);
        go("/login");
      }
    })();
  }, [fetchUser, go]);

  const handleSetMain = (id) => {
    setMain(id).catch((e) => {
      console.error("메인 주소 설정 실패:", e);
      const msg =
        e?.response?.data || e.message || "잠시 후 다시 시도해주세요.";
      error("메인 주소 설정 실패", msg);
    });
  };

  const handleLogout = async () => {
    await logout();
    goMain();
  };

  const handleAddressSave = async (updated) => {
    try {
      if (updated.id) {
        await updateAddress(updated.id, updated);
      } else {
        await addAddress(updated);
      }
      setEditingAddress(null);
    } catch (e) {
      console.error("주소 저장 실패", e);
      const msg =
        e?.response?.data || e.message || "주소 저장 중 문제가 발생했습니다.";
      error("주소 저장 실패", msg);
    }
  };

  if (!user) {
    return <div className={styles.container}>로그인이 필요합니다.</div>;
  }
  return (
    <>
      {editingAddress && (
        <AddressModal
          mode={editingAddress.mode}
          address={editingAddress.address}
          onClose={() => setEditingAddress(null)}
          onSave={handleAddressSave}
        />
      )}
      <div className={styles.profileContainer}>
        <h2 className={styles.profileTitle}>PROFILE 프로필</h2>

        {/* 내 정보 */}
        <div
          className={styles.infoToggleHeader}
          onClick={() => setShowInfo((prev) => !prev)}
        >
          <div
            className={styles.settingTitle}
            onClick={() => go("/editprofile")}
            title="프로필 수정"
          >
            <span>내 정보</span>
            <TbSettings className={styles.settingIcon} />
          </div>
          <span
            className={`${styles.arrow} ${showInfo ? styles.down : styles.up}`}
          >
            <BsCaretUpFill />
          </span>
        </div>
        <div
          className={`${styles.infoPanel} ${
            showInfo ? styles.open : styles.closed
          }`}
        >
          <div className={styles.info}>
            <p>
              <strong>아이디:</strong> {user.username}
            </p>
            <p>
              <strong>이름:</strong> {user.name}
            </p>
            <p>
              <strong>성별:</strong>&nbsp;
              {user?.gender ? formatGender(user.gender) : "비공개"}
            </p>
            <p>
              <strong>전화번호:</strong> {user.phone}
            </p>
            <p>
              <strong>이메일:</strong> {user.email}
            </p>
            <p>
              <strong>생일:</strong>&nbsp;
              {user?.birth ? formatKoreanDate(user.birth) : "비공개"}
            </p>
            <p>
              <strong>가입일:</strong>&nbsp;
              {user?.createdDate
                ? formatKoreanDate(user.createdDate)
                : "비공개"}
            </p>
          </div>
        </div>

        {/* 주소 관리 */}
        <div
          className={styles.infoToggleHeader}
          onClick={() => setShowAddress((prev) => !prev)}
        >
          <div className={styles.settingTitle} title="주소 추가">
            <span>주소 관리</span>
            <TbSettingsPlus
              className={styles.settingIcon}
              onClick={(e) => {
                e.stopPropagation();
                setEditingAddress({ mode: "add", address: {} });
              }}
            />
          </div>
          <span
            className={`${styles.arrow} ${
              showAddress ? styles.down : styles.up
            }`}
          >
            <BsCaretUpFill />
          </span>
        </div>
        <div
          className={`${styles.infoPanel} ${
            showAddress ? styles.open : styles.closed
          }`}
        >
          <div className={styles.addressList}>
            {loading ? (
              <p>주소를 불러오는 중입니다...</p>
            ) : addressList.length > 0 ? (
              addressList.map((addr) => (
                <div key={addr.id} className={styles.addressItem}>
                  <div>
                    <label>
                      <input
                        type="radio"
                        name="main"
                        checked={addr.id === mainId}
                        onChange={() => handleSetMain(addr.id)}
                      />
                      <strong>
                        {addr.name}
                        <FiEdit2
                          className={styles.editIcon}
                          title="별명 수정"
                          onClick={() =>
                            setEditingAddress({ mode: "edit", address: addr })
                          }
                        />
                      </strong>
                      ({addr.addressNo})
                      <p>
                        <strong>주소:</strong> {addr.baseAddress}
                      </p>
                      <p>
                        <strong>상세:</strong> {addr.detail}
                      </p>
                    </label>
                  </div>
                  <div>
                    <button
                      className={styles.modifyButton}
                      onClick={() => deleteAddress(addr.id)}
                    >
                      삭제
                    </button>
                  </div>
                </div>
              ))
            ) : (
              <p>등록된 주소가 없습니다.</p>
            )}
          </div>
        </div>

        {/* 로그인 관리 */}
        <div
          className={styles.infoToggleHeader}
          onClick={() => setShowLogin((prev) => !prev)}
        >
          <span>로그인 관리</span>
          <span
            className={`${styles.arrow} ${showLogin ? styles.down : styles.up}`}
          >
            <BsCaretUpFill />
          </span>
        </div>
        <div
          className={`${styles.infoPanel} ${
            showLogin ? styles.open : styles.closed
          }`}
        >
          <div className={styles.loginInfo}>
            <p onClick={handleLogout} className={styles.logoutButton}>
              로그아웃
            </p>
            <p onClick={withdraw}>회원 탈퇴</p>
          </div>
        </div>
      </div>
    </>
  );
};

export default MyPage;
