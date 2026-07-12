import { useState, useCallback } from "react";
import { WishContext } from "../Contexts";
import { wishApi } from "./Api";
import { error } from "../util/alertUtil";

const WishProvider = ({ children }) => {
  const [wishItems, setWishItems] = useState([]);

  const loadWishList = useCallback(async () => {
    try {
      const res = await wishApi.get();
      setWishItems(res.data);
    } catch (e) {
      error("찜 목록 불러오기 실패", e?.response?.data || e.message);
    }
  }, []);

  const addToWish = useCallback(async (item) => {
    try {
      await wishApi.post("", { itemId: item.id });
      await loadWishList();
    } catch (e) {
      error("찜 추가 실패", e?.response?.data || e.message);
    }
  }, [loadWishList]);

  const removeFromWish = useCallback(async (id) => {
    try {
      await wishApi.delete(`/wishlist/${id}`);
      await loadWishList();
    } catch (e) {
      error("찜 삭제 실패", e?.response?.data || e.message);
    }
  }, [loadWishList]);

  const clearWish = useCallback(() => {
    setWishItems([]);
  }, []);

  return (
    <WishContext.Provider
      value={{ loadWishList, wishItems, addToWish, removeFromWish, clearWish }}
    >
      {children}
    </WishContext.Provider>
  );
};

export default WishProvider;
