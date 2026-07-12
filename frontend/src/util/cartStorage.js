const CART_STORAGE_KEY = "cartItems";

export const cartItemKey = ({ itemId, colorId, sizeId }) =>
  `${itemId}_${colorId}_${sizeId}`;

export const normalizeCartItem = (item) => {
  const itemId = Number(item.itemId ?? item.i_id);
  const colorId = Number(item.colorId);
  const sizeId = Number(item.sizeId);
  const quantity = Math.max(1, Number(item.quantity ?? item.amount ?? 1));

  return {
    ...item,
    key: item.key || cartItemKey({ itemId, colorId, sizeId }),
    itemId,
    colorId,
    sizeId,
    quantity,
    price: Number(item.price) || 0,
    img_url: item.img_url || item.mainImageUrl || "",
    mainImageUrl: item.mainImageUrl || item.img_url || "",
    created: item.created || new Date().toISOString(),
  };
};

export const readCart = () => {
  try {
    const stored = JSON.parse(localStorage.getItem(CART_STORAGE_KEY) || "[]");
    return Array.isArray(stored) ? stored.map(normalizeCartItem) : [];
  } catch {
    return [];
  }
};

export const writeCart = (items) => {
  localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(items));
};

export const mergeCartItems = (currentItems, incomingItems) => {
  const merged = currentItems.map(normalizeCartItem);

  incomingItems.map(normalizeCartItem).forEach((incoming) => {
    const index = merged.findIndex((item) => item.key === incoming.key);
    if (index >= 0) {
      merged[index] = {
        ...merged[index],
        quantity: merged[index].quantity + incoming.quantity,
      };
    } else {
      merged.push(incoming);
    }
  });

  return merged;
};

export const removeCartItems = (items, keys) => {
  const keySet = new Set(keys);
  return items.filter((item) => !keySet.has(item.key));
};
