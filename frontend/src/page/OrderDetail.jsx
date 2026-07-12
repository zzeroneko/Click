import { useCallback, useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { orderApi } from "../api/Api";
import styles from "../assets/style-sheet/OrderHistory.module.css";

const statusText = {
  PENDING: "결제대기",
  PAID: "결제완료",
  SHIPPED: "배송중",
  DELIVERED: "배송완료",
  CANCELLED: "취소",
};

const OrderDetail = () => {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const loadOrder = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const res = await orderApi.get(`/${id}`);
      setOrder(res.data);
    } catch (e) {
      setError(e?.response?.data?.error || "주문 정보를 불러오지 못했습니다.");
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    loadOrder();
  }, [loadOrder]);

  if (loading) return <div className={styles.empty}>로딩중...</div>;
  if (error) {
    return (
      <div className={styles.empty}>
        {error}
        <button type="button" className={styles.retryBtn} onClick={loadOrder}>다시 시도</button>
      </div>
    );
  }
  if (!order) return null;

  const shipping = order.shipping || {};

  return (
    <div className={styles.container}>
      <h2 className={styles.title}>ORDER 주문상세</h2>
      <p className={styles.meta}>
        상태: {statusText[order.status] || order.status} /{" "}
        {Number(order.amount || 0).toLocaleString()}원
      </p>

      <h3 className={styles.sectionTitle}>상품</h3>
      <div className={styles.list}>
        {(order.items || []).map((item) => (
          <div
            className={styles.row}
            key={`${item.itemId}-${item.colorId}-${item.sizeId}`}
          >
            <div className={styles.info}>
              <h3 className={styles.itemName}>{item.itemName}</h3>
              <p>{item.colorName} / {item.sizeName}</p>
              <p>{item.quantity}개</p>
            </div>
            <div className={styles.amount}>
              {Number(item.lineAmount || item.unitPrice * item.quantity).toLocaleString()}원
            </div>
          </div>
        ))}
      </div>

      <h3 className={styles.sectionTitle}>배송정보</h3>
      <div className={styles.shippingBox}>
        <p>{shipping.customer}</p>
        <p>{shipping.phone}</p>
        <p>
          {shipping.postcode ? `(${shipping.postcode}) ` : ""}
          {shipping.address}
        </p>
        {shipping.deliveryRequest && <p>요청: {shipping.deliveryRequest}</p>}
      </div>
    </div>
  );
};

export default OrderDetail;
