import { beforeEach, describe, expect, it, vi } from "vitest";
import {
  cartItemKey,
  mergeCartItems,
  readCart,
  removeCartItems,
} from "./cartStorage";

describe("cartStorage", () => {
  beforeEach(() => {
    const values = new Map();
    vi.stubGlobal("localStorage", {
      clear: () => values.clear(),
      getItem: (key) => values.get(key) ?? null,
      setItem: (key, value) => values.set(key, value),
    });
  });

  it("uses the product option as the stable cart key", () => {
    expect(cartItemKey({ itemId: 1, colorId: 2, sizeId: 3 })).toBe("1_2_3");
  });

  it("merges duplicate options and normalizes quantity", () => {
    const result = mergeCartItems(
      [{ itemId: 1, colorId: 2, sizeId: 3, quantity: 1, price: 1000 }],
      [{ itemId: 1, colorId: 2, sizeId: 3, quantity: 2, price: 1000 }]
    );

    expect(result).toHaveLength(1);
    expect(result[0]).toMatchObject({ key: "1_2_3", quantity: 3 });
  });

  it("removes only completed order items", () => {
    const items = [
      { key: "1_2_3" },
      { key: "4_5_6" },
    ];
    expect(removeCartItems(items, ["1_2_3"])).toEqual([{ key: "4_5_6" }]);
  });

  it("recovers safely from invalid storage", () => {
    localStorage.setItem("cartItems", "{invalid");
    expect(readCart()).toEqual([]);
  });
});
