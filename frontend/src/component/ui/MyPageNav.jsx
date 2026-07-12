import styles from "../../assets/style-sheet/MyPageNav.module.css";
import { Outlet } from "react-router-dom";
import Footer from "./Footer";
import { useEffect } from "react";
import { useAuth } from "../../hook/useContexts";
import useNav from "../../hook/useNav";

const MyPageNav = () => {
  const { go } = useNav();
  const { user, loading } = useAuth();

  useEffect(() => {
    if (!loading && !user) {
      go("/login");
    }
  }, [go, loading, user]);

  if (loading) {
    return <div>사용자 정보를 확인하는 중입니다.</div>;
  }

  return (
    <div>
      <div className={styles.layoutContainer}>
        <nav className={styles.sidebar}>
          <h2 className={styles.menuTitle} onClick={() => go("/#top")}>
            CLICK!
          </h2>
          <ul className={styles.menuList}>
            <li onClick={() => go("/mypage/profile")}>Profile</li>
            <li onClick={() => go("/mypage/setting")}>Setting</li>
            <li onClick={() => go("/mypage/orders")}>OrderList</li>
            <li onClick={() => go("/mypage/cart")}>Cart</li>
            <li onClick={() => go("/mypage/wishlist")}>Wishlist</li>
          </ul>
        </nav>

        <main className={styles.contentArea}>
          <Outlet />
        </main>
      </div>
      <Footer />
    </div>
  );
};

export default MyPageNav;
