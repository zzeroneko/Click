const ORDER_DRAFT_KEY = "clickOrderDraft";

export const saveOrderDraft = (draft) => {
  sessionStorage.setItem(ORDER_DRAFT_KEY, JSON.stringify(draft));
};

export const readOrderDraft = () => {
  try {
    return JSON.parse(sessionStorage.getItem(ORDER_DRAFT_KEY) || "null");
  } catch {
    return null;
  }
};

export const clearOrderDraft = () => {
  sessionStorage.removeItem(ORDER_DRAFT_KEY);
};
