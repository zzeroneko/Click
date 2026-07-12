import axios from "axios";

const back_url = import.meta.env.VITE_BACKEND_URL;
const sessionConfig = {
  withCredentials: true,
  withXSRFToken: true,
  xsrfCookieName: "XSRF-TOKEN",
  xsrfHeaderName: "X-XSRF-TOKEN",
};

Object.assign(axios.defaults, sessionConfig);

export const api = axios.create({
  ...sessionConfig,
});

export const authApi = axios.create({
  baseURL: `${back_url}/auth`,
  ...sessionConfig,
});

export const addressApi = axios.create({
  baseURL: `${back_url}/auth/address`,
  ...sessionConfig,
});

export const wishApi = axios.create({
  baseURL: `${back_url}/api/wishlist`,
  ...sessionConfig,
});

export const orderApi = axios.create({
  baseURL: `${back_url}/api/orders`,
  ...sessionConfig,
});

export const paymentApi = axios.create({
  baseURL: `${back_url}/api/payment`,
  ...sessionConfig,
});

// 공지사항 전체(또는 활성화된) 목록 가져오기
export async function fetchNotices() {
  // const res = await api.get(`/api/notices/popup`); // 팝업용 공지사항만 받아옴
  // return res.data;
}

export const itemApi = axios.create({
  baseURL: `${back_url}/api/items`,
  ...sessionConfig,
});

export const initializeCsrf = () => authApi.get("/csrf");
