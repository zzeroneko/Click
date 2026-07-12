import { beforeEach, describe, expect, it } from "vitest";
import { clearOrderDraft, readOrderDraft, saveOrderDraft } from "./orderDraft";

describe("orderDraft", () => {
  beforeEach(() => sessionStorage.clear());

  it("restores an interrupted checkout", () => {
    const draft = { items: [{ key: "1_2_3" }], postcode: "12345" };
    saveOrderDraft(draft);
    expect(readOrderDraft()).toEqual(draft);
  });

  it("clears a completed checkout", () => {
    saveOrderDraft({ items: [] });
    clearOrderDraft();
    expect(readOrderDraft()).toBeNull();
  });
});
