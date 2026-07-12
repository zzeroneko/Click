import { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { orderApi } from "../api/Api";
import styles from "../assets/style-sheet/OrderHistory.module.css";

const statusText = {
  PENDING: "결제대기",
  PAID: "결제완료",
  SHIPPED: "배송중",
  DELIVERED: "배송완료",
  CANCELLED: "취소",
};

const OrderList = () => {
  const navigate = useNavigate();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadOrders = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const res = await orderApi.get("");
      setOrders(Array.isArray(res.data) ? res.data : []);
    } catch (e) {
      setError(e?.response?.data?.error || "주문 내역을 불러오지 못했습니다.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadOrders();
  }, [loadOrders]);

  if (loading) return <div className={styles.empty}>로딩중...</div>;

  return (
    <div className={styles.container}>
      <h2 className={styles.title}>ORDER 주문내역</h2>

      {error ? (
        <div className={styles.empty}>
          {error}
          <button type="button" className={styles.retryBtn} onClick={loadOrders}>다시 시도</button>
        </div>
      ) : orders.length === 0 ? (
        <div className={styles.empty}>주문 내역이 없습니다.</div>
      ) : (
        <div className={styles.list}>
          {orders.map((order) => {
            const firstName = order.items?.[0]?.itemName || "주문상품";
            const more = (order.items?.length || 0) > 1 ? ` 외 ${order.items.length - 1}건` : "";
            return (
              <div
                key={order.id}
                className={styles.item}
                onClick={() => navigate(`/mypage/orders/${order.id}`)}
              >
                <div className={styles.info}>
                  <h3 className={styles.itemName}>{firstName}{more}</h3>
                  <p>{statusText[order.status] || order.status}</p>
                  <p>{order.createdAt ? String(order.createdAt).replace("T", " ").slice(0, 16) : ""}</p>
                </div>
                <div className={styles.amount}>
                  {Number(order.amount || 0).toLocaleString()}원
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default OrderList;
