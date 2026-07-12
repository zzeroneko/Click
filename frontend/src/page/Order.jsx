import { useEffect, useMemo, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import * as PortOne from "@portone/browser-sdk/v2";
import styles from "../assets/style-sheet/Order.module.css";
import DaumPostcode from "react-daum-postcode";
import { useAddress, useAuth, useCart } from "../hook/useContexts";
import { orderApi, paymentApi } from "../api/Api";
import {
  clearOrderDraft,
  readOrderDraft,
  saveOrderDraft,
} from "../util/orderDraft";

const Order = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const restoredDraft = useMemo(() => readOrderDraft(), []);
  const initialItems = location.state?.orderItems || restoredDraft?.items || [];
  const [items, setItems] = useState(initialItems);
  const { user, loading, isAuthenticated } = useAuth();
  const { removeOrderedItems } = useCart();
  const { addressList } = useAddress();
  const [customer, setCustomer] = useState(restoredDraft?.customer || "");
  const [address, setAddress] = useState(restoredDraft?.address || "");
  const [detailAddress, setDetailAddress] = useState(restoredDraft?.detailAddress || "");
  const [phone1, setPhone1] = useState("010");
  const [phoneRest, setPhoneRest] = useState("");
  const [isPostcodeOpen, setIsPostcodeOpen] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [message, setMessage] = useState("");
  const deliveryOptions = [
    "문 앞에 놓아주세요",
    "경비실에 맡겨주세요",
    "직접 수령하겠습니다",
    "배송 전 연락주세요",
    "직접 입력"
  ];
  const [selectedDeliveryOption, setSelectedDeliveryOption] = useState("");
  const [customDeliveryRequest, setCustomDeliveryRequest] = useState("");
  const [postcode, setPostcode] = useState(restoredDraft?.postcode || "");

  const storeId = import.meta.env.VITE_PORTONE_STORE_ID;
  const channelKey = import.meta.env.VITE_PORTONE_CHANNEL_KEY;

  useEffect(() => {
    if (loading) return;
    if (!isAuthenticated) {
      navigate("/login", { replace: true, state: { from: "/order" } });
      return;
    }
    setCustomer((current) => current || user?.name || "");
    const digits = (user?.phone || "").replace(/\D/g, "");
    if (digits.length >= 10) {
      setPhone1(digits.slice(0, 3));
      setPhoneRest(digits.slice(3));
    }
  }, [isAuthenticated, loading, navigate, user]);

  useEffect(() => {
    const mainAddress = addressList.find((entry) => entry.main || entry.isMain);
    if (mainAddress?.detail) {
      setAddress((current) => current || mainAddress.detail);
    }
  }, [addressList]);

  useEffect(() => {
    if (items.length === 0 && !loading) {
      navigate("/mypage/cart", { replace: true });
    }
  }, [items.length, loading, navigate]);

  useEffect(() => {
    if (items.length > 0) {
      saveOrderDraft({ items, customer, postcode, address, detailAddress });
    }
  }, [address, customer, detailAddress, items, postcode]);

  const handleQtyChange = (idx, qty) => {
    setItems(items.map((item, i) =>
      i === idx ? { ...item, quantity: Math.max(1, qty) } : item
    ));
  };

  const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);

  const handleOrder = async () => {
    if (isSubmitting) return;
    const phone = phone1 + phoneRest;
    if (!customer || !address || !detailAddress || !phoneRest) {
      setMessage("배송지 정보를 모두 입력해 주세요.");
      return;
    }
    if (phoneRest.length !== 8) {
      setMessage("연락처 뒷자리는 8자리여야 합니다.");
      return;
    }
    if (phone.length < 10 || phone.length > 11) {
      setMessage("연락처는 10~11자리 숫자만 입력 가능합니다.");
      return;
    }
    if (!storeId || !channelKey) {
      setMessage("결제 설정이 없습니다. (VITE_PORTONE_STORE_ID / CHANNEL_KEY)");
      return;
    }

    setIsSubmitting(true);
    setMessage("");
    try {
      const orderResponse = await orderApi.post("", {
        customer,
        postcode,
        address: `${address} ${detailAddress}`.trim(),
        phone,
        email: user?.email || "",
        deliveryRequest: selectedDeliveryOption === "직접 입력"
          ? customDeliveryRequest
          : selectedDeliveryOption,
        items: items.map(item => ({
          itemId: item.itemId,
          colorId: item.colorId,
          sizeId: item.sizeId,
          quantity: item.quantity,
        })),
      });
      const createdOrder = orderResponse.data;
      const orderName = items.map((item) => item.itemName).join(", ");

      const paymentResponse = await PortOne.requestPayment({
        storeId,
        channelKey,
        paymentId: createdOrder.paymentId,
        totalAmount: createdOrder.amount,
        orderName,
        currency: "CURRENCY_KRW",
        payMethod: "CARD",
        customerName: customer,
        customerEmail: user?.email || "",
        customerMobilePhone: phone,
      });

      if (!paymentResponse) {
        throw new Error("결제 응답을 받지 못했습니다.");
      }
      if (paymentResponse.code) {
        setMessage(paymentResponse.message || "결제가 취소되었습니다.");
        return;
      }

      await paymentApi.post("/verify", {
        paymentId: createdOrder.paymentId,
      });
      removeOrderedItems(items.map((item) => item.key).filter(Boolean));
      clearOrderDraft();
      navigate(`/mypage/orders/${createdOrder.id}`, { replace: true });
    } catch (error) {
      const responseMessage =
        error?.response?.data?.error ||
        error?.response?.data?.message ||
        error?.message;
      setMessage(responseMessage || "주문 처리 중 오류가 발생했습니다.");
    } finally {
      setIsSubmitting(false);
    }
  };

  if (loading || items.length === 0) {
    return <div className={styles.orderContainer}>로딩중...</div>;
  }

  return (
    <div className={styles.orderContainer}>
      <h2 className={styles.orderTitle}>주문/결제</h2>
      <section className={styles.section}>
        <h3 className={styles.sectionTitle}>주문 상품</h3>
        <table className={styles.orderTable}>
          <thead>
            <tr>
              <th>이미지</th>
              <th>상품명</th>
              <th>옵션</th>
              <th>수량</th>
              <th>가격</th>
            </tr>
          </thead>
          <tbody>
            {items.map((item, idx) => (
              <tr key={item.key || idx}>
                <td>
                  <img
                    src={item.mainImageUrl || item.img_url}
                    alt=""
                    style={{ width: 60, height: 60, objectFit: "cover", borderRadius: 8 }}
                  />
                </td>
                <td>{item.itemName}</td>
                <td>{item.colorName} / {item.sizeName}</td>
                <td>
                  <input
                    type="number"
                    min={1}
                    value={item.quantity}
                    onChange={(e) => handleQtyChange(idx, Number(e.target.value))}
                    className={styles.qtyInput}
                  />
                </td>
                <td>{(item.price * item.quantity).toLocaleString()}원</td>
              </tr>
            ))}
          </tbody>
        </table>
        <div className={styles.totalBox}>
          총액: <span className={styles.total}>{total.toLocaleString()}원</span>
        </div>
      </section>
      <section className={styles.section}>
        <h3 className={styles.sectionTitle}>배송지 정보</h3>
        <input
          placeholder="이름"
          value={customer}
          onChange={(e) => setCustomer(e.target.value)}
          className={styles.input}
        />
        <div className={styles.flexGap8}>
          <select
            value={phone1}
            onChange={(e) => setPhone1(e.target.value)}
            className={styles.input + " " + styles.width80}
          >
            <option value="010">010</option>
            <option value="011">011</option>
            <option value="016">016</option>
            <option value="017">017</option>
            <option value="018">018</option>
            <option value="019">019</option>
          </select>
          <input
            type="text"
            value={phoneRest}
            onChange={(e) => {
              let v = e.target.value.replace(/[^0-9]/g, "");
              if (v.length > 8) v = v.slice(0, 8);
              setPhoneRest(v);
            }}
            className={styles.input + " " + styles.width120}
            maxLength={8}
            placeholder="연락처"
          />
        </div>
        <input
          placeholder="우편번호"
          value={postcode}
          readOnly
          onClick={() => setIsPostcodeOpen(true)}
          className={styles.input + " " + styles.width120}
        />
        <input
          placeholder="주소"
          value={address}
          readOnly
          onClick={() => setIsPostcodeOpen(true)}
          className={styles.input + " " + styles.cursorPointer}
        />
        <input
          placeholder="상세주소"
          value={detailAddress}
          onChange={(e) => setDetailAddress(e.target.value)}
          className={styles.input}
        />
        <div className={styles.flexColumnGap8}>
          <select
            value={selectedDeliveryOption}
            onChange={(e) => setSelectedDeliveryOption(e.target.value)}
            className={styles.input + " " + styles.width100}
          >
            <option value="">택배 요청사항 선택</option>
            {deliveryOptions.map((opt) => (
              <option key={opt} value={opt}>{opt}</option>
            ))}
          </select>
          {selectedDeliveryOption === "직접 입력" && (
            <input
              type="text"
              placeholder="기타 요청사항을 입력하세요"
              value={customDeliveryRequest}
              onChange={(e) => setCustomDeliveryRequest(e.target.value)}
              className={styles.input}
            />
          )}
        </div>
        {isPostcodeOpen && (
          <div className={styles.fixedModalBg}>
            <div className={styles.modalBox}>
              <DaumPostcode
                onComplete={(data) => {
                  setAddress(data.address);
                  setPostcode(data.zonecode);
                  setIsPostcodeOpen(false);
                }}
                autoClose
              />
              <button onClick={() => setIsPostcodeOpen(false)} className={styles.marginTop10}>닫기</button>
            </div>
          </div>
        )}
      </section>
      <section className={styles.section}>
        <h3 className={styles.sectionTitle}>이메일</h3>
        <input
          placeholder="이메일"
          value={user?.email || ""}
          className={styles.input}
          readOnly
        />
      </section>
      {message && <div className={styles.statusMessage}>{message}</div>}
      <button
        onClick={handleOrder}
        className={styles.orderButton}
        disabled={isSubmitting || !storeId || !channelKey}
      >
        {isSubmitting
          ? "처리 중..."
          : storeId && channelKey
            ? "결제하기"
            : "결제 설정 필요"}
      </button>
    </div>
  );
};

export default Order;
