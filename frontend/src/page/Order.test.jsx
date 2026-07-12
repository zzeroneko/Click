import { afterEach, describe, expect, it, vi } from "vitest";
import { cleanup, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import Order from "./Order";

vi.mock("../hook/useContexts", () => ({
  useAuth: () => ({
    user: { name: "테스터", email: "test@example.com", phone: "01012345678" },
    loading: false,
    isAuthenticated: true,
  }),
  useCart: () => ({ removeOrderedItems: vi.fn() }),
  useAddress: () => ({ addressList: [] }),
}));

vi.mock("../api/Api", () => ({
  orderApi: { post: vi.fn() },
  paymentApi: { post: vi.fn() },
}));

describe("Order", () => {
  afterEach(() => {
    cleanup();
    sessionStorage.clear();
  });

  it("disables checkout when PortOne env is missing", () => {
    render(
      <MemoryRouter
        initialEntries={[{
          pathname: "/order",
          state: {
            orderItems: [{
              key: "1_2_3",
              itemId: 1,
              colorId: 2,
              sizeId: 3,
              itemName: "테스트 상품",
              colorName: "검정",
              sizeName: "M",
              quantity: 1,
              price: 1000,
            }],
          },
        }]}
      >
        <Routes>
          <Route path="/order" element={<Order />} />
        </Routes>
      </MemoryRouter>
    );

    const button = screen.getByRole("button", { name: "결제 설정 필요" });
    expect(button.disabled).toBe(true);
  });
});
