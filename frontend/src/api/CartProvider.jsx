import { useCallback, useMemo, useState } from "react";
import { CartContext } from "../Contexts";
import {
  mergeCartItems,
  normalizeCartItem,
  readCart,
  removeCartItems,
  writeCart,
} from "../util/cartStorage";

export const CartProvider = ({ children }) => {
  const [cartItems, setCartItems] = useState(readCart);

  const updateItems = useCallback((updater) => {
    setCartItems((current) => {
      const updated = updater(current);
      writeCart(updated);
      return updated;
    });
  }, []);

  const addToCart = useCallback(
    (products) => {
      const incoming = Array.isArray(products) ? products : [products];
      updateItems((current) => mergeCartItems(current, incoming));
    },
    [updateItems]
  );

  const removeFromCart = useCallback(
    (key) => updateItems((current) => removeCartItems(current, [key])),
    [updateItems]
  );

  const removeOrderedItems = useCallback(
    (keys) => updateItems((current) => removeCartItems(current, keys)),
    [updateItems]
  );

  const updateQuantity = useCallback(
    (key, quantity) =>
      updateItems((current) =>
        current.map((item) =>
          item.key === key
            ? normalizeCartItem({ ...item, quantity: Math.max(1, quantity) })
            : item
        )
      ),
    [updateItems]
  );

  const clearCart = useCallback(() => updateItems(() => []), [updateItems]);

  const total = useMemo(
    () =>
      cartItems.reduce(
        (sum, item) => sum + item.price * item.quantity,
        0
      ),
    [cartItems]
  );

  return (
    <CartContext.Provider
      value={{
        cartItems,
        addToCart,
        removeFromCart,
        removeOrderedItems,
        updateQuantity,
        clearCart,
        total,
      }}
    >
      {children}
    </CartContext.Provider>
  );
};
export default CartProvider;
