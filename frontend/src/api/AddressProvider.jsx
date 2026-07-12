import { useState, useEffect, useCallback } from "react";
import { addressApi } from "./Api";
import { AddressContext } from "../Contexts";
import { useAuth } from "../hook/useContexts";

const AddressProvider = ({ children }) => {
  const [addressList, setAddressList] = useState([]);
  const [mainId, setMainId] = useState(null);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  const loadAddresses = useCallback(async () => {
    try {
      const res = await addressApi.get();
      setAddressList(res.data);
      const main = res.data.find((a) => a.main || a.isMain);
      setMainId(main?.addressNo ?? null);
    } catch (e) {
      console.error("주소 목록 불러오기 실패", e);
      setAddressList([]);
      setMainId(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (user) {
      loadAddresses();
    } else {
      setAddressList([]);
      setMainId(null);
      setLoading(false);
    }
  }, [user, loadAddresses]);

  const addAddress = useCallback(async (dto) => {
    try {
      const res = await addressApi.post(dto);
      setAddressList((prev) => [...prev, res.data]);
      if (res.data.main || res.data.isMain) setMainId(res.data.addressNo);
      return res.data;
    } catch (e) {
      console.error("주소 추가 실패", e);
      throw e;
    }
  }, []);

  const updateAddress = useCallback(async (id, dto) => {
    try {
      const res = await addressApi.put(`/${id}`, dto);
      setAddressList((prev) => prev.map((a) => (a.addressNo === id ? res.data : a)));
      if (res.data.main || res.data.isMain) setMainId(res.data.addressNo);
      return res.data;
    } catch (e) {
      console.error("주소 수정 실패", e);
      throw e;
    }
  }, []);

  const deleteAddress = useCallback(
    async (id) => {
      try {
        await addressApi.delete(`/${id}`);
        setAddressList((prev) => prev.filter((a) => a.addressNo !== id));
        if (mainId === id) setMainId(null);
      } catch (e) {
        console.error("주소 삭제 실패", e);
        throw e;
      }
    },
    [mainId]
  );

  const setMain = useCallback(
    async (id) => {
      const found = addressList.find((a) => a.addressNo === id);
      if (!found || found.main || found.isMain) return;

      try {
        await addressApi.patch(`/${id}/main`);
        setAddressList((prev) =>
          prev.map((a) =>
            a.addressNo === id
              ? { ...a, main: true, isMain: true }
              : { ...a, main: false, isMain: false }
          )
        );
        setMainId(id);
      } catch (e) {
        console.error("대표 주소 설정 실패", e);
        throw e;
      }
    },
    [addressList]
  );

  return (
    <AddressContext.Provider
      value={{
        addressList,
        mainId,
        loading,
        loadAddresses,
        addAddress,
        updateAddress,
        deleteAddress,
        setMain,
      }}
    >
      {children}
    </AddressContext.Provider>
  );
};

export default AddressProvider;
