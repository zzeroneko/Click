import { afterEach, describe, expect, it, vi } from "vitest";
import { cleanup, render, screen, waitFor } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import OrderList from "./OrderList";
import { orderApi } from "../api/Api";

vi.mock("../api/Api", () => ({
  orderApi: { get: vi.fn() },
}));

describe("OrderList", () => {
  afterEach(() => {
    cleanup();
    vi.clearAllMocks();
  });

  it("shows empty message", async () => {
    orderApi.get.mockResolvedValue({ data: [] });
    render(
      <MemoryRouter>
        <OrderList />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText("주문 내역이 없습니다.")).toBeTruthy();
    });
  });

  it("renders order rows", async () => {
    orderApi.get.mockResolvedValue({
      data: [{
        id: 1,
        paymentId: "payment-1",
        status: "PAID",
        amount: 12000,
        items: [{ itemName: "테스트 상품" }],
        createdAt: "2026-07-12T10:00:00",
      }],
    });
    render(
      <MemoryRouter>
        <OrderList />
      </MemoryRouter>
    );

    expect(await screen.findByText("테스트 상품")).toBeTruthy();
    expect(screen.getByText("결제완료")).toBeTruthy();
    expect(screen.getByText("12,000원")).toBeTruthy();
  });
});
