import styles from "../assets/style-sheet/Cart.module.css";
import { useState } from "react";
import { warning } from "../util/alertUtil";
import useNav from "../hook/useNav";
import { useCart } from "../hook/useContexts";

// 백엔드에서 내려주는 이미지 경로(/uploads/...)를 그대로 사용 (dev에서는 Vite proxy가 백엔드로 전달)
function getImageUrl(url) {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  return url.startsWith('/') ? url : '/' + url;
}

const Cart = () => {
  const { go } = useNav();
  const {
    cartItems,
    updateQuantity,
    removeFromCart,
    clearCart,
  } = useCart();
  const [checkedItems, setCheckedItems] = useState({});

  // 수량 변경
  const handleAmountChange = (key, diff) => {
    const item = cartItems.find((cartItem) => cartItem.key === key);
    if (item) updateQuantity(key, item.quantity + diff);
  };

  // 삭제
  const handleDelete = (key) => {
    removeFromCart(key);
    setCheckedItems(prev => {
      const updated = { ...prev };
      delete updated[key];
      return updated;
    });
  };

  // 체크박스
  const handleCheck = (key) => {
    setCheckedItems((prev) => ({
      ...prev,
      [key]: !prev[key],
    }));
  };

  // 주문하기
  const handleOrder = () => {
    const orderedItems = cartItems.filter(item => checkedItems[item.key]);
    if (orderedItems.length === 0) {
      warning("선택된 상품이 없습니다", "주문할 상품을 선택해주세요.");
      return;
    }
    go("/order", { state: { orderItems: orderedItems } });
  };

  // 전체 선택/해제
  const areAllChecked = cartItems.length > 0 && cartItems.every(item => checkedItems[item.key]);
  const toggleAllChecked = () => {
    if (areAllChecked) {
      setCheckedItems({});
    } else {
      const allChecked = {};
      cartItems.forEach((item) => {
        allChecked[item.key] = true;
      });
      setCheckedItems(allChecked);
    }
  };

  // 총합 계산
  const getTotalPrice = () => {
    return cartItems.reduce((total, item) => {
      if (checkedItems[item.key]) {
        const price = Number(item.price) || 0;
        return total + price * (item.quantity ?? 1);
      }
      return total;
    }, 0).toLocaleString();
  };

  // 최신순 정렬
  const sortedCartItems = [...cartItems].sort((a, b) => new Date(b.created) - new Date(a.created));

  return (
    <div className={styles.cartContainer}>
      <h2 className={styles.cartTitle}>CART 장바구니</h2>

      {cartItems.length === 0 ? (
        <div className={styles.emptyCart}>장바구니가 비었습니다.</div>
      ) : (
        <>
          <div className={styles.cartList}>
            {sortedCartItems.map((c) => (
              <div key={c.key} className={styles.cartItem}>
                <input
                  type="checkbox"
                  checked={!!checkedItems[c.key]}
                  onChange={() => handleCheck(c.key)}
                  className={styles.cartCheckbox}
                  id={`check-${c.key}`}
                />
                <img
                  src={getImageUrl(c.img_url)}
                  alt="상품 이미지"
                  className={styles.cartImage}
                  onClick={() => go(`/item/${c.itemId}#top`)}
                />
                <label htmlFor={`check-${c.key}`} className={styles.cartInfo}>
                  <h3 className={styles.itemName}>{c.itemName}</h3>
                  <p>색상: {c.colorName}</p>
                  <p>사이즈: {c.sizeName}</p>
                  <p>가격: {Number(c.price).toLocaleString()}원</p>
                  <div className={styles.controls}>
                    <button onClick={() => handleAmountChange(c.key, -1)}>-</button>
                    <input
                      type="number"
                      min={1}
                      value={c.quantity ?? 1}
                      onChange={e => {
                        const val = Number(e.target.value);
                        if (!isNaN(val) && val > 0) {
                          updateQuantity(c.key, val);
                        }
                      }}
                      className={styles.amount}
                    />
                    <button onClick={() => handleAmountChange(c.key, 1)}>+</button>
                  </div>
                </label>
                <button className={styles.deleteBtn} onClick={() => handleDelete(c.key)}>삭제</button>
              </div>
            ))}
          </div>

          {/* 하단 주문 바 */}
          <div className={styles.orderSummary}>
            <div className={styles.totalPrice}>
              <span>총합: {getTotalPrice()}원</span>
            </div>
            <div className={styles.orderBar}>
              <button
                className={styles.selectAllBtn}
                onClick={toggleAllChecked}
              >
                {areAllChecked ? "전체 해제" : "전체 선택"}
              </button>
              <div>
                <button className={styles.orderBtn} onClick={() => {
                  if (cartItems.length === 0) {
                    alert("장바구니가 비어있습니다.");
                    return;
                  } else if (confirm("장바구니를 비우시겠습니까?")) {
                    clearCart();
                    setCheckedItems({});
                  }
                }}>
                  전체 비우기
                </button>
                &nbsp;
                <button className={styles.orderBtn} onClick={handleOrder}>
                  선택한 상품 주문하기
                </button>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default Cart;